package com.ticketguard.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteLocatorConfig {

    @Value("${ticketguard.services.inventory-url}")
    private String inventoryServiceUrl;

    @Value("${ticketguard.services.order-url}")
    private String orderServiceUrl;

    @Value("${ticketguard.gateway.source}")
    private String gatewaySource;

    @Bean
    public RouteLocator ticketGuardRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("inventory_route", r -> r
                        .path("/api/v1/inventory/**", "/api/v1/admin/inventory/**")
                        .filters(f -> f.addRequestHeader("X-Gateway-Source", gatewaySource))
                        .uri(inventoryServiceUrl))

                .route("order_route", r -> r
                        .path("/api/v1/orders/**")
                        .filters(f -> f.addRequestHeader("X-Gateway-Source", gatewaySource))
                        .uri(orderServiceUrl))

                .build();
    }
}