package com.ticketguard.order.model.dto;

public record OrderResponse(
        String orderId,
        String status,
        String message
) {}