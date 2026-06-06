package com.ticketguard.fraud.model.event;

public record OrderValidatedEvent(
        String orderId,
        String userId,
        String ticketId,
        double amount,
        boolean isValid,
        String reason
) {}