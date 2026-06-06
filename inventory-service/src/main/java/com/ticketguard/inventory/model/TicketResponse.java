package com.ticketguard.inventory.model;

public record TicketResponse(
        boolean success,
        String message,
        String ticketId
) {}