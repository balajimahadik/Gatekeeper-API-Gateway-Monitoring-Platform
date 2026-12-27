package gatekeeper.gateway.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;

@Component
@lombok.extern.slf4j.Slf4j
public record Traffic(KafkaTemplate<String,String> kafka, ObjectMapper mapper) implements EventSink {
    public record Event(String id,long organizationId,String routeId,int status,long durationMs,Instant at,String correlationId,boolean replayed) {}
    public void send(long org,String route,int status,long start,String correlation,boolean replayed) {
        try {
            var e = new Event(UUID.randomUUID().toString(), org,route,status,(System.nanoTime()-start)/1000000,Instant.now(),correlation,replayed);
            kafka.send("gateway-access-v1",Long.toString(org),mapper.writeValueAsString(e))
                .whenComplete((r,x)-> {if(x!=null) log.warn("Access event unavailable",x);});
        } catch (RuntimeException x) { log.warn("Access event unavailable",x); }
    }
}
