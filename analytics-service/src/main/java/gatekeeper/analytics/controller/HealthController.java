package gatekeeper.analytics.controller;
import gatekeeper.analytics.dto.responseDto.HealthResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;

@RestController
public record HealthController(MongoTemplate db) {
    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health(){
        try{
            db.executeCommand("{ping:1}");
            return ResponseEntity.ok(new HealthResponse("analytics","UP"));
        }catch(RuntimeException e){
            return ResponseEntity.status(503).body(new HealthResponse("analytics","DOWN"));
        }
    }
}
