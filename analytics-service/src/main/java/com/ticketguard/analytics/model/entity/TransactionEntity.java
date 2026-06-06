package com.ticketguard.analytics.model.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;

@Entity
@Table(name = "transactions")
@Getter
public class TransactionEntity {

    @Id
    @Column(name = "order_id")
    private String orderId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "concert_id", nullable = false)
    private String concertId;

    @Column(name = "region_code", nullable = false)
    private String regionCode;

    @Column(name = "amount", nullable = false)
    private double amount;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public TransactionEntity() {}

    public TransactionEntity(String orderId, String userId, String concertId, String regionCode, double amount, String status) {
        this.orderId = orderId;
        this.userId = userId;
        this.concertId = concertId;
        this.regionCode = regionCode;
        this.amount = amount;
        this.status = status;
        this.createdAt = Instant.now();
    }
}