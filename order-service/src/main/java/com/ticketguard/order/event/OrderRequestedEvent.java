package com.ticketguard.order.event;

public record OrderRequestedEvent(
        String orderId,
        String userId,
        String ticketId,
        double amount,
        String ipAddress
) {}