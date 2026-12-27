package gatekeeper.management.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Slf4j
public class ConfigPublisher {
    public record Change(String action) {}
    private final KafkaTemplate<String,String> kafka;
    private final String topic;

    public ConfigPublisher(KafkaTemplate<String,String> kafka,
                           @Value("${gateway.kafka.configuration-topic}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    @TransactionalEventListener
    public void afterCommit(Change change) {
        try {
            kafka.send(topic, change.action()).whenComplete((result, error) -> {
                if (error != null) log.warn("Gateway refresh notification failed", error);
            });
        } catch (RuntimeException e) {
            log.warn("Gateway must use scheduled refresh", e);
        }
    }
}
