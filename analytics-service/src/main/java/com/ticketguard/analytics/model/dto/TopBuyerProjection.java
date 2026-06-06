package com.ticketguard.analytics.model.dto;

public interface TopBuyerProjection {
    String getUserId();
    String getRegionCode();
    Double getUserSpent();
    Double getRevenueContributionPercentage();
}