package com.ticketguard.order.model.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Document(collection = "orders")
@Builder(toBuilder = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDocument {
    @Id
    private String id;
    private String userId;
    private String ticketId;
    private double amount;
    private OrderStatus status;
    private Instant createdAt;
}