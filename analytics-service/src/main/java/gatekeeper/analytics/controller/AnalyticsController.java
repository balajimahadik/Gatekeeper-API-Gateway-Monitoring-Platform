package gatekeeper.analytics.controller;

import gatekeeper.analytics.AccessLog;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.net.URI;
import java.net.http.*;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import java.util.*;
import org.bson.Document;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final MongoTemplate db;
    private final URI profile;
    private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    public AnalyticsController(MongoTemplate db,@Value("${management.url}") String base){
        this.db=db;
        this.profile=URI.create(base+"/api/tenant/organization");
    }

    static long tenant(Jwt jwt){
        if(!"TENANT_ADMIN".equals(jwt.getClaimAsString("role")) ||
                !(jwt.getClaim("organizationId") instanceof Number n) || n.longValue()<1)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return n.longValue();
    }

    @GetMapping("/summary")
    public Map<String,Object> summary(@AuthenticationPrincipal Jwt jwt,
             @RequestParam(defaultValue="60") int minutes,@RequestParam(required=false) String routeId) {
        long org=tenant(jwt);
        if(minutes<1 || minutes>1440) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        // Recheck organization status so suspension takes effect before token expiry.
        try{
            var request=HttpRequest.newBuilder(profile).timeout(Duration.ofSeconds(4))
                .header("Authorization","Bearer "+jwt.getTokenValue()).build();
            int status=client.send(request,HttpResponse.BodyHandlers.discarding()).statusCode();
            if(status!=200) throw new ResponseStatusException(status>=500?HttpStatus.SERVICE_UNAVAILABLE:HttpStatus.FORBIDDEN);
        } catch(InterruptedException e){
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        } catch(IOException e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);}
        Instant now=Instant.now();
        Criteria filter=Criteria.where("organizationId").is(org).and("at").gte(now.minusSeconds(minutes*60L)).lte(now);
        if(routeId!=null && !routeId.isBlank()) filter.and("routeId").is(routeId);
        // Group in MongoDB so only per-route summaries cross the network.
        var groupStage = new Document("_id", new Document("route","$routeId").append("code","$status"))
            .append("count",new Document("$sum",1))
            .append("duration",new Document("$sum","$durationMs"))
            .append("replays",new Document("$sum",new Document("$cond",List.of("$replayed",1,0))));
        var fields = new Document("_id",0).append("route","$_id.route").append("code","$_id.code")
            .append("count",1).append("duration",1).append("replays",1);
        var pipeline = newAggregation(match(filter),context -> new Document("$group",groupStage),
                context -> new Document("$project",fields),
                context -> new Document("$sort",new Document("count",-1).append("route",1).append("code",1)));
        var rows=db.aggregate(pipeline,AccessLog.class,Document.class).getMappedResults();
        return summarize(rows);
    }

    static Map<String,Object> summarize(List<Document> rows){
        long total=0,success=0,errors=0,limited=0,duration=0,replays=0;
        for(Document row:rows){
            int status=((Number)row.get("code")).intValue();
            long count=((Number)row.get("count")).longValue();
            total+=count;
            replays+=((Number)row.getOrDefault("replays",0)).longValue();
            duration+=((Number)row.get("duration")).longValue();
            if(status>=200 && status<300) success+=count;
            if(status>=400) errors+=count;
            if(status==429) limited+=count;
        }
        return Map.of("total",total,"replays",replays,"success",success,"errors",errors,"rateLimited",limited,
            "averageMs",total==0?0:Math.round((double)duration/total),"rows",rows);
    }
}
