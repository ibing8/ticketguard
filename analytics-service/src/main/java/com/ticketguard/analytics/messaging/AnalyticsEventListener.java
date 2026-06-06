package com.ticketguard.analytics.messaging;

import com.ticketguard.analytics.model.entity.TransactionEntity;
import com.ticketguard.analytics.model.event.OrderValidatedEvent;
import com.ticketguard.analytics.repository.SalesAnalyticsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@Slf4j
public class AnalyticsEventListener {

    private final SalesAnalyticsRepository repository;
    private final Random random = new Random();

    public AnalyticsEventListener(SalesAnalyticsRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = "order-validated", groupId = "${spring.kafka.consumer.group-id}")
    public void processValidatedOrder(OrderValidatedEvent event) {
        if (event.isValid()) {

            String concertId = event.ticketId().split("-")[0] + "-" + event.ticketId().split("-")[1];

            String[] regions = {"JKT", "SBY", "BDG"};
            String regionCode = regions[random.nextInt(regions.length)];

            TransactionEntity transaction = new TransactionEntity(
                    event.orderId(),
                    event.userId(),
                    concertId,
                    regionCode,
                    event.amount(),
                    "SUCCESS"
            );

            repository.save(transaction);
            log.info("Transaksi finansial disimpan ke DB Analytics: Order {}", event.orderId());
        }
    }
}