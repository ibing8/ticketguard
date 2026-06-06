package com.ticketguard.audit.messaging;

import com.ticketguard.audit.model.entity.SecurityAuditLog;
import com.ticketguard.audit.model.event.OrderValidatedEvent;
import com.ticketguard.audit.repository.SecurityAuditRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class AuditEventListener {

    private final SecurityAuditRepository repository;

    public AuditEventListener(SecurityAuditRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "order-validated", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(OrderValidatedEvent event) {
        if (!event.isValid()) {
            SecurityAuditLog logEntry = new SecurityAuditLog(
                    event.orderId(),
                    "FRAUD_ALERT",
                    "Pesanan ditolak. Alasan: " + event.reason()
            );
            repository.save(logEntry);
            System.out.println("Audit Log tersimpan di Elasticsearch untuk Order ID: " + event.orderId());
        }
    }
}