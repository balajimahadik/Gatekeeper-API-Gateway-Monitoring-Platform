package gatekeeper.analytics;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.apache.kafka.clients.admin.NewTopic;

@Component
public record AccessConsumer(MongoTemplate db,ObjectMapper json) {
    @Bean
    static NewTopic accessTopic(){return TopicBuilder.name("gateway-access-v1").partitions(1).replicas(1).build();}

    @KafkaListener(topics="gateway-access-v1",groupId="gatekeeper-analytics-v1")
    public void accept(String message){
        AccessLog event=json.readValue(message,AccessLog.class);
        if(event.id()==null || event.organizationId()<1 || event.at()==null || event.routeId()==null)
            throw new IllegalArgumentException("Invalid event");
        db.save(event);
    }
}
