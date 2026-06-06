package com.ticketguard.fraud.model.event;

public record OrderRequestedEvent(
        String orderId,
        String userId,
        String ticketId,
        double amount,
        String ipAddress
) {}