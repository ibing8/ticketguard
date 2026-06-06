package com.ticketguard.analytics.controller;

import com.ticketguard.analytics.model.dto.TopBuyerProjection;
import com.ticketguard.analytics.repository.SalesAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final SalesAnalyticsRepository analyticsRepository;

    @GetMapping("/dashboard/top-buyers/{concertId}")
    public ResponseEntity<List<TopBuyerProjection>> getTopBuyersReport(@PathVariable String concertId) {

        List<TopBuyerProjection> reportData = analyticsRepository.findTopBuyersPerRegionWithContribution(concertId);

        return ResponseEntity.ok(reportData);
    }
}