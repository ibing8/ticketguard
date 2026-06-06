package com.ticketguard.inventory.strategy;
import com.ticketguard.inventory.model.TicketRequest;

public interface ValidationStrategy {
    boolean validate(TicketRequest request);
    String getStrategyName();
}