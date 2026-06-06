package com.ticketguard.fraud.messaging;

import com.ticketguard.fraud.model.event.OrderValidatedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ValidatedOrderPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "order-validated";

    public ValidatedOrderPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(OrderValidatedEvent event) {
        kafkaTemplate.send(TOPIC, event.orderId(), event);
    }
}