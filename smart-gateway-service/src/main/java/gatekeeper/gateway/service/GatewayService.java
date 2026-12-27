package gatekeeper.gateway.service;

import gatekeeper.gateway.dto.*;
import gatekeeper.gateway.exception.GatewayPolicyException;
import gatekeeper.gateway.model.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.net.URI;
import java.net.http.*;
import java.net.http.HttpRequest;
import org.springframework.http.HttpHeaders;
import java.io.IOException;

@Service
public class GatewayService {
    private static final Set<String> INPUT = Set.of("accept","content-type","authorization","if-none-match","idempotency-key","accept-language","content-encoding");
    private static final Set<String> OUTPUT = Set.of("content-type","content-encoding","cache-control","etag","last-modified","retry-after","content-language","vary");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final RouteRegistry routes;
    private final ObjectMapper objectMapper;
    private final RateLimitService limits;
    private final IdempotencyService duplicates;
    private final EventSink traffic;
    private final Map<Long,String> keys = new HashMap<>();
    private final Set<String> origins;

    public GatewayService(RouteRegistry routes,ObjectMapper mapper,RateLimitService limits,
            IdempotencyService duplicates,EventSink traffic,
            @Value("${gateway.origins}") String targets,@Value("${gateway.keys}") String credentials) {
        this.routes=routes;
        this.objectMapper=mapper;
        this.limits=limits;
        this.duplicates=duplicates;
        this.traffic=traffic;
        this.origins=Set.of(targets.split(","));
        for(String pair:credentials.split(",")){
            String[] item=pair.split("=",2);
            if(item.length!=2 || item[1].isBlank()) throw new IllegalArgumentException("Expected organizationId=key");
            keys.put(Long.valueOf(item[0]),item[1]);
        }
    }

    public ResponseEntity<byte[]> handle(HttpServletRequest req) {
        long start=System.nanoTime();
        String cid=req.getHeader("X-Correlation-ID");
        if(cid==null || !cid.matches("[a-zA-Z0-9._-]{1,100}")) cid=UUID.randomUUID().toString();
        var match=routes.find(req.getRequestURI());
        if(match.isEmpty()) return error(HttpStatus.NOT_FOUND,"Route unavailable",cid,null);
        GatewayRoute route=match.get().getGatewayRoute();
        HttpHeaders headers=new HttpHeaders();
        headers.set("X-Correlation-ID",cid);
        ResponseEntity<byte[]> response;
        try {
            response=forward(req,match.get(),headers,cid);
        } catch(GatewayPolicyException e) {
            response=error(e.getStatus(),e.getMessage(),cid,headers);
        } catch(HttpTimeoutException e) {
            response=error(HttpStatus.GATEWAY_TIMEOUT,"Upstream timeout",cid,headers);
        } catch(IOException e) {
            response=error(HttpStatus.BAD_GATEWAY,"Upstream unavailable",cid,headers);
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
            response=error(HttpStatus.SERVICE_UNAVAILABLE,"Interrupted",cid,headers);
        } catch(IllegalArgumentException e) {
            response=error(HttpStatus.BAD_REQUEST,"Invalid request or route",cid,headers);
        } catch(RuntimeException e) {
            response=error(HttpStatus.SERVICE_UNAVAILABLE,"Policy unavailable",cid,headers);
        }
        traffic.send(route.getOrganizationId(),route.getRouteId(),response.getStatusCode().value(),start,cid,
                "true".equals(response.getHeaders().getFirst("Idempotency-Replayed")));
        return response;
    }

    private ResponseEntity<byte[]> forward(HttpServletRequest req, CompiledRoute match,HttpHeaders out,String cid)
            throws IOException,InterruptedException {
        GatewayRoute r=match.getGatewayRoute();
        String key=keys.get(r.getOrganizationId());
        if(key==null || !key.equals(req.getHeader("X-API-Key")))
            return error(HttpStatus.UNAUTHORIZED,"Invalid API key",cid,out);
        String method=req.getMethod();
        if(!r.getAllowedMethods().contains(method)){
            out.set("Allow",String.join(", ",r.getAllowedMethods()));
            return error(HttpStatus.METHOD_NOT_ALLOWED,"Method not allowed",cid,out);
        }
        RateLimitResult limit=limits.check(r,req.getRemoteAddr());
        out.putAll(rateLimitHeaders(limit));
        if(!limit.isAllowed()){
            out.set("Retry-After",Long.toString(limit.getRetryAfterSeconds()));
            return error(HttpStatus.TOO_MANY_REQUESTS,"Rate limit exceeded",cid,out);
        }
        URI uri=target(match,req.getRequestURI(),req.getQueryString(),origins);
        byte[] body=req.getInputStream().readNBytes(4194305);
        if(body.length>4194304) return error(HttpStatus.valueOf(413),"Request too large",cid,out);
        // Step 3. Atomically reserve the POST or replay a completed response.
        IdempotencyService.Claim claim = null;
        if (r.isIdempotencyEnabled() && method.equals("POST")) {
            claim = duplicates.begin(r, req, body);
            if (claim.cached() != null) {
                var saved = claim.cached();
                saved.headers().forEach((name,values) -> out.addAll(name,values));
                out.set("Idempotency-Replayed","true");
                return ResponseEntity.status(saved.status()).headers(out).body(saved.body());
            }
        }

        // Step 4. Apply request headers without forwarding the gateway API key.
        HttpHeaders input=new HttpHeaders();
        for(String name:INPUT) if(req.getHeader(name)!=null) input.set(name,req.getHeader(name));
        rules(r,"REQUEST",input);
        input.set("X-Correlation-ID",cid);
        var builder=HttpRequest.newBuilder(uri).timeout(Duration.ofMillis(r.getResponseTimeoutMs()));
        input.forEach((name,values)->values.forEach(value->builder.header(name,value)));
        var request=builder.method(method,body.length==0 ? HttpRequest.BodyPublishers.noBody() :
                HttpRequest.BodyPublishers.ofByteArray(body)).build();
        // Step 5. Forward the request to the configured origin.
        var upstream=client.send(request,HttpResponse.BodyHandlers.ofByteArray());
        // Step 6. Transform upstream response headers.
        HttpHeaders transformed = new HttpHeaders();
        upstream.headers().map().forEach((name,values)->{
            if(OUTPUT.contains(name.toLowerCase(Locale.ROOT))) transformed.addAll(name,values);
        });
        rules(r,"RESPONSE",transformed);

        // Step 7. Save only upstream headers. Rate counters and correlation IDs are per attempt.
        if (claim != null) {
            duplicates.complete(claim, upstream.statusCode(), transformed, upstream.body());
            out.set("Idempotency-Replayed","false");
        }

        // Step 8. Return the original HTTP status, transformed headers and bytes.
        out.putAll(transformed);
        out.set("X-Correlation-ID",cid);
        return ResponseEntity.status(upstream.statusCode()).headers(out).body(upstream.body());
    }

    static URI target(CompiledRoute match,String path,String query,Set<String> origins){
        GatewayRoute r=match.getGatewayRoute();
        String base=r.getTargetBaseUrl().replaceFirst("/$","");
        if(!origins.contains(base) || !path.startsWith(match.getSourcePathPrefix()))
            throw new IllegalArgumentException();
        String suffix=path.substring(match.getSourcePathPrefix().length());
        String prefix=r.getTargetPathPrefix().replaceFirst("/$","");
        String dest=prefix+suffix;
        if(dest.isEmpty()) dest="/";
        if(!dest.startsWith("/") || dest.contains("//") || dest.matches("(?i).*(%2e|%2f|%5c|%25|[?#;]).*")
            || Arrays.asList(dest.split("/")).stream().anyMatch(s->s.equals(".")||s.equals("..")))
            throw new IllegalArgumentException();
        return URI.create(base+dest+(query==null?"":"?"+query));
    }

    static void rules(GatewayRoute route,String direction,HttpHeaders headers){
        for(HeaderRule rule:route.getHeaderRules()){
            if(!direction.equals(rule.getDirection())) continue;
            String name=rule.getHeaderName();
            if("REMOVE".equals(rule.getAction())) headers.remove(name);
            else if(name.matches("(?i)x-[a-z0-9-]+") && !name.matches("(?i)x-(api-key|forwarded.*|real-ip|ratelimit.*|correlation-id)")
                    && !rule.getHeaderValue().matches("(?s).*[\\r\\n].*"))
                headers.set(name,rule.getHeaderValue());
        }
    }
    private HttpHeaders rateLimitHeaders(RateLimitResult result) {
        HttpHeaders headers = new HttpHeaders();
        if(result.getLimit() > 0) {
            headers.set("X-RateLimit-Limit", String.valueOf(result.getLimit()));
            headers.set("X-RateLimit-Remaining", String.valueOf(result.getRemaining()));
        }
        return headers;
    }

    private ResponseEntity<byte[]> error(HttpStatus status,
                                         String message,
                                         String correlationId,
                                         HttpHeaders additionalHeaders) {

        GatewayErrorResponse response = new GatewayErrorResponse(status.value(), message,
                correlationId, LocalDateTime.now());

        HttpHeaders headers = additionalHeaders == null ? new HttpHeaders() : additionalHeaders;

        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Correlation-ID", correlationId);

        return ResponseEntity.status(status).headers(headers)
                .body(objectMapper.writeValueAsString(response).getBytes(StandardCharsets.UTF_8));
    }
}
