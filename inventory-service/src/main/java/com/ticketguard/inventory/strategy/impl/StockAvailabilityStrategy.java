package com.ticketguard.inventory.strategy.impl;

import com.ticketguard.inventory.model.TicketRequest;
import com.ticketguard.inventory.repository.RedisCacheService;
import com.ticketguard.inventory.strategy.ValidationStrategy;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class StockAvailabilityStrategy implements ValidationStrategy {

    private final RedisCacheService cacheService;

    public StockAvailabilityStrategy(RedisCacheService cacheService) {
        this.cacheService = cacheService;
    }

    @Override
    public boolean validate(TicketRequest request) {
        return cacheService.getTicketStock(request.ticketId()) > 0;
    }

    @Override
    public String getStrategyName() { return "STOCK_AVAILABILITY"; }
}