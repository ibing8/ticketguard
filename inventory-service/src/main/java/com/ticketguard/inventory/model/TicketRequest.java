package com.ticketguard.inventory.model;

public record TicketRequest(
        String userId,
        String ticketId,
        String userAgent,
        int clickRatePerSecond
) {}