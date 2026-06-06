package com.ticketguard.fraud.messaging;

import com.ticketguard.fraud.model.entity.SecurityAuditLog;
import com.ticketguard.fraud.model.event.OrderRequestedEvent;
import com.ticketguard.fraud.model.event.OrderValidatedEvent;
import com.ticketguard.fraud.repository.SecurityAuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionListener {

    private final SecurityAuditRepository auditRepository;
    private final ValidatedOrderPublisher publisher;

    @KafkaListener(
            topics = "${ticketguard.kafka.topic.orders}",
            groupId = "${ticketguard.kafka.group-id.fraud}",
            containerFactory = "batchFactory"
    )
    public void processOrderBatch(List<OrderRequestedEvent> events) {
        log.info("Menerima batch pesanan sejumlah: {} event", events.size());

        Map<String, Long> ipFrequencyMap = events.stream()
                .collect(Collectors.groupingBy(OrderRequestedEvent::ipAddress, Collectors.counting()));

        List<String> blacklistedIps = ipFrequencyMap.entrySet().stream()
                .filter(entry -> entry.getValue() > 3)
                .map(Map.Entry::getKey)
                .toList();

        Map<Boolean, List<OrderRequestedEvent>> partitionedOrders = events.stream()
                .collect(Collectors.partitioningBy(event -> !blacklistedIps.contains(event.ipAddress())));

        List<OrderRequestedEvent> validOrders = partitionedOrders.get(true);
        List<OrderRequestedEvent> fraudulentOrders = partitionedOrders.get(false);

        log.info("Hasil Analisis - Valid: {}, Fraud: {}", validOrders.size(), fraudulentOrders.size());

        validOrders.forEach(event -> {
            OrderValidatedEvent validatedEvent = new OrderValidatedEvent(
                    event.orderId(), event.userId(), event.ticketId(), event.amount(), true, "VALID"
            );
            publisher.publish(validatedEvent);
        });

        if (!fraudulentOrders.isEmpty()) {
            List<SecurityAuditLog> auditLogs = fraudulentOrders.stream()
                    .map(event -> new SecurityAuditLog(
                            "BOT_DETECTED",
                            "Terdeteksi " + ipFrequencyMap.get(event.ipAddress()) + " pesanan dari IP yang sama dalam satu waktu.",
                            event.ipAddress()
                    ))
                    .toList();

            auditRepository.saveAll(auditLogs);

            fraudulentOrders.forEach(event -> {
                OrderValidatedEvent rejectedEvent = new OrderValidatedEvent(
                        event.orderId(), event.userId(), event.ticketId(), event.amount(), false, "BOT_DETECTED"
                );
                publisher.publish(rejectedEvent);
            });
        }
    }
}