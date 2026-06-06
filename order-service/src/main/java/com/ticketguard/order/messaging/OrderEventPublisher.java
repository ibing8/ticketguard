package com.ticketguard.order.messaging;

import com.ticketguard.order.event.OrderRequestedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "ticket-orders";

    public OrderEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(OrderRequestedEvent event) {
        kafkaTemplate.send(TOPIC, event.orderId(), event);
        log.info("Event diterbitkan ke Kafka untuk Order ID: {}", event.orderId());
    }
}