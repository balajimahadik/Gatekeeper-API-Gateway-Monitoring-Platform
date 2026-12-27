package gatekeeper.gateway.service;

import gatekeeper.gateway.dto.GatewayRoute;
import gatekeeper.gateway.exception.GatewayPolicyException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class IdempotencyService {
    private static final DefaultRedisScript<String> CLAIM = new DefaultRedisScript<>("""
        local value = redis.call('GET', KEYS[1])
        if value then return value end
        redis.call('SET', KEYS[1], ARGV[1], 'EX', 86400)
        return 'OWNER'
        """, String.class);
    private static final DefaultRedisScript<Long> FINISH = new DefaultRedisScript<>("""
        if redis.call('GET', KEYS[1]) ~= ARGV[1] then return 0 end
        redis.call('SET', KEYS[1], ARGV[2], 'EX', 86400)
        return 1
        """, Long.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper json;

    public IdempotencyService(StringRedisTemplate redis, ObjectMapper json) {
        this.redis = redis;
        this.json = json;
    }

    public record Snapshot(String fingerprint, int status, Map<String,List<String>> headers, byte[] body) {}
    public record Claim(String key, String owner, String fingerprint, Snapshot cached) {}

    private String fingerprint(HttpServletRequest request, GatewayRoute route, byte[] body) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            var parts = Arrays.asList(request.getRequestURI(), request.getQueryString(),
                    route.getConfigurationVersion(), route.getTargetBaseUrl(), route.getTargetPathPrefix(),
                    request.getHeader("Authorization"), request.getHeader("X-API-Key"),
                    request.getHeader("Content-Type"), request.getHeader("Accept"),
                    request.getHeader("Content-Encoding"),request.getHeader("Accept-Language"),
                    request.getHeader("If-None-Match"));
            digest.update(json.writeValueAsBytes(parts));
            return HexFormat.of().formatHex(digest.digest(body));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public Claim begin(GatewayRoute route, HttpServletRequest request, byte[] body) {
        String id = request.getHeader("Idempotency-Key");
        if (id == null || !id.matches("[a-zA-Z0-9._:-]{1,128}"))
            throw new GatewayPolicyException(HttpStatus.BAD_REQUEST,"Valid Idempotency-Key required","BAD_KEY");
        String key = "gateway:post:" + route.getOrganizationId() + ":" + route.getId() + ":"
                + Base64.getUrlEncoder().withoutPadding().encodeToString(id.getBytes(StandardCharsets.UTF_8));
        String fingerprint = fingerprint(request, route, body);
        String owner = "PENDING:" + UUID.randomUUID();
        String result = redis.execute(CLAIM, List.of(key), owner);
        if (result == null) throw new IllegalStateException("No Redis response");
        if (result.equals("OWNER")) return new Claim(key, owner, fingerprint, null);
        if (!result.startsWith("{"))
            throw new GatewayPolicyException(HttpStatus.CONFLICT,"POST pending or outcome unknown","PENDING");
        Snapshot saved = json.readValue(result, Snapshot.class);
        if (!fingerprint.equals(saved.fingerprint()))
            throw new GatewayPolicyException(HttpStatus.CONFLICT,"Key already used for a different request","KEY_CONFLICT");
        return new Claim(key, null, fingerprint, saved);
    }

    public void complete(Claim claim, int status, HttpHeaders headers, byte[] body) {
        Map<String,List<String>> copy = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        headers.forEach((name,values) -> copy.put(name, List.copyOf(values)));
        Snapshot response = new Snapshot(claim.fingerprint(), status, copy, body);
        Long stored = redis.execute(FINISH, List.of(claim.key()), claim.owner(), json.writeValueAsString(response));
        if (!Long.valueOf(1).equals(stored)) throw new IllegalStateException("Reservation lost");
    }
}
