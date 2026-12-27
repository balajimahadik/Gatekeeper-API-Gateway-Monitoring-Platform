package gatekeeper.analytics.controller;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.bson.Document;
import java.util.List;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

class SummaryTest {
    @Test void weightedTotals(){
        var result=AnalyticsController.summarize(List.of(
            new Document("code",200).append("count",3).append("duration",300).append("replays",2),
            new Document("code",429).append("count",1).append("duration",20)));
        assertEquals(2L,result.get("replays"));
        assertEquals(4L,result.get("total"));
        assertEquals(80L,result.get("averageMs"));
        assertEquals(1L,result.get("errors"));
        assertEquals(1L,result.get("rateLimited"));
    }
    @Test void empty(){assertEquals(0L,AnalyticsController.summarize(List.of()).get("averageMs"));}
    @Test void tenantClaim(){
        var jwt=Jwt.withTokenValue("example").header("alg","HS256").claim("role","TENANT_ADMIN").claim("organizationId",7).build();
        assertEquals(7L,AnalyticsController.tenant(jwt));
    }
    @Test void rejectPlatformRole(){
        var jwt=Jwt.withTokenValue("example").header("alg","HS256").claim("role","PLATFORM_ADMIN").build();
        assertThrows(ResponseStatusException.class,()->AnalyticsController.tenant(jwt));
    }
}
