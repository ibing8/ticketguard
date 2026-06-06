package com.ticketguard.inventory.strategy.impl;

import com.ticketguard.inventory.model.TicketRequest;
import com.ticketguard.inventory.strategy.ValidationStrategy;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class BotDetectionStrategy implements ValidationStrategy {
    @Override
    public boolean validate(TicketRequest request) {
        boolean isBot = request.userAgent().toLowerCase().contains("bot") ||
                request.userAgent().contains("curl") ||
                request.clickRatePerSecond() > 10;
        return !isBot;
    }

    @Override
    public String getStrategyName() { return "BOT_DETECTION"; }
}