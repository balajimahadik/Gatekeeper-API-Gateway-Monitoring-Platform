package gatekeeper.analytics;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

class EventTest {
    @Test void accessEventContract(){
        var event=new ObjectMapper().readValue("""
            {"id":"event1","organizationId":1,"routeId":"orders","status":200,
            "durationMs":50,"at":"2026-12-01T12:00:00Z","correlationId":"req1"}
            """,AccessLog.class);
        assertEquals(1L,event.organizationId());
        assertFalse(event.replayed());
        assertEquals("orders",event.routeId());
        assertEquals("2026-12-01T12:00:00Z",event.at().toString());
    }
}
