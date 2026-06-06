package com.ticketguard.order.model.dto;

public record OrderRequest(
        String userId,
        String ticketId,
        double amount
) {}