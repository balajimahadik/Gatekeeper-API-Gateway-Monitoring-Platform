package gatekeeper.analytics;

import java.time.Instant;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.annotation.Id;

@Document("access_events")
@CompoundIndex(name="tenant_time",def="{'organizationId':1,'at':-1}")
public record AccessLog(@Id String id,long organizationId,String routeId,int status,long durationMs,
    @Indexed(expireAfter="30d") Instant at,String correlationId,Boolean replayed) {
    public AccessLog { replayed = Boolean.TRUE.equals(replayed); }
}
