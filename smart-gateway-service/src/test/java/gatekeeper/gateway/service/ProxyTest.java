package gatekeeper.gateway.service;

import gatekeeper.gateway.dto.*;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.mock.web.MockHttpServletRequest;
import tools.jackson.databind.ObjectMapper;
import java.net.InetSocketAddress;
import java.util.*;
import java.nio.charset.StandardCharsets;

class ProxyTest {
    private HttpServer server;
    private GatewayRoute route;
    private GatewayService gateway;
    private int observed;
    private boolean wasReplay;
    private int upstreamCalls;
    private IdempotencyService store;
    private org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory factory;

    @BeforeEach void setup() throws Exception {
        server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/orders",exchange->{
            upstreamCalls++;
            String result=exchange.getRequestURI()+" "+exchange.getRequestHeaders().getFirst("X-Test")+" "
                +exchange.getRequestHeaders().getFirst("X-API-Key")+" "+new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8);
            byte[] data=result.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(201,data.length);
            exchange.getResponseBody().write(data);
            exchange.close();
        });
        server.start();
        String base="http://127.0.0.1:"+server.getAddress().getPort();
        route=new GatewayRoute();
        route.setId(2L);
        route.setOrganizationId(1L);
        route.setRouteId("orders");
        route.setTargetBaseUrl(base);
        route.setTargetPathPrefix("/orders");
        route.setPathPattern("/foodfast/orders/**");
        route.setAllowedMethods(Set.of("GET","POST"));
        route.setResponseTimeoutMs(3000);
        HeaderRule rule=new HeaderRule();
        rule.setDirection("REQUEST");
        rule.setAction("ADD");
        rule.setHeaderName("X-Test");
        rule.setHeaderValue("checked");
        route.setHeaderRules(List.of(rule));
        var registry=new RouteRegistry();
        registry.replaceAll(List.of(route));
        String port = System.getenv("GK_TEST_REDIS_PORT");
        if(port!=null){
            factory=new org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory("127.0.0.1",Integer.parseInt(port));
            factory.afterPropertiesSet();
        }
        store=new IdempotencyService(factory==null?null:new org.springframework.data.redis.core.StringRedisTemplate(factory),new ObjectMapper());
        gateway=new GatewayService(registry,new ObjectMapper(),new RateLimitService(null),store,
            (org,name,code,start,cid,replayed)->{observed=code;wasReplay=replayed;},base,"1=example");
    }
    @AfterEach void close(){server.stop(0);if(factory!=null)factory.destroy();}
    MockHttpServletRequest request(String method){
        var req=new MockHttpServletRequest(method,"/foodfast/orders/23");
        req.addHeader("X-API-Key","example");
        return req;
    }
    @Test void forwardPost(){
        var req=request("POST");
        req.setQueryString("q=one%20two");
        req.setContent("hello".getBytes(StandardCharsets.UTF_8));
        var result=gateway.handle(req);
        assertEquals(201,result.getStatusCode().value());
        assertEquals(201,observed);
        assertEquals("/orders/23?q=one%20two checked null hello",new String(result.getBody(),StandardCharsets.UTF_8));
        assertNotNull(result.getHeaders().getFirst("X-Correlation-ID"));
    }
    @Test void invalidKey(){assertEquals(401,gateway.handle(new MockHttpServletRequest("GET","/foodfast/orders/1")).getStatusCode().value());}
    @Test void invalidMethod(){assertEquals(405,gateway.handle(request("DELETE")).getStatusCode().value());}
    @Test void unknownRoute(){assertEquals(404,gateway.handle(new MockHttpServletRequest("GET","/unknown")).getStatusCode().value());}
    @Test void requiresIdempotencyKey(){
        route.setIdempotencyEnabled(true);
        assertEquals(400,gateway.handle(request("POST")).getStatusCode().value());
    }
    @Test void rejectOtherOrigin(){
        route.setTargetBaseUrl("https://other.invalid");
        assertEquals(400,gateway.handle(request("GET")).getStatusCode().value());
    }

    @Test void replayThroughRedis(){
        Assumptions.assumeTrue(factory!=null);
        route.setIdempotencyEnabled(true);
        HeaderRule rule=new HeaderRule();
        rule.setDirection("RESPONSE");
        rule.setAction("ADD");
        rule.setHeaderName("X-Orders");
        rule.setHeaderValue("created");
        route.setHeaderRules(List.of(rule));
        var req=request("POST");
        req.addHeader("Idempotency-Key",UUID.randomUUID().toString());
        req.setContent(new byte[]{1,2,3});
        var first=gateway.handle(req);
        assertEquals(201,first.getStatusCode().value());
        req.setContent(new byte[]{1,2,3});
        var second=gateway.handle(req);
        assertEquals(201,second.getStatusCode().value());
        assertArrayEquals(first.getBody(),second.getBody());
        assertTrue(wasReplay);
        assertEquals("true",second.getHeaders().getFirst("Idempotency-Replayed"));
        assertEquals("created",second.getHeaders().getFirst("X-Orders"));
        assertNotEquals(first.getHeaders().getFirst("X-Correlation-ID"),second.getHeaders().getFirst("X-Correlation-ID"));
        req.setContent(new byte[]{4});
        assertEquals(409,gateway.handle(req).getStatusCode().value());
        req.addHeader("Authorization","Bearer another");
        req.setContent(new byte[]{1,2,3});
        assertEquals(409,gateway.handle(req).getStatusCode().value());
        assertFalse(wasReplay);
        assertEquals(1,upstreamCalls);
    }

    @Test void concurrentClaim(){
        Assumptions.assumeTrue(factory!=null);
        route.setIdempotencyEnabled(true);
        var req=request("POST");
        req.addHeader("Idempotency-Key",UUID.randomUUID().toString());
        store.begin(route,req,new byte[0]);
        assertEquals(409,gateway.handle(req).getStatusCode().value());
        assertEquals(0,upstreamCalls);
    }
}
