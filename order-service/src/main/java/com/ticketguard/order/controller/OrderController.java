package com.ticketguard.order.controller;

import com.ticketguard.order.model.dto.OrderRequest;
import com.ticketguard.order.model.dto.OrderResponse;
import com.ticketguard.order.service.OrderProcessingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderProcessingService orderService;

    public OrderController(OrderProcessingService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    public ResponseEntity<OrderResponse> placeOrder(
            @RequestBody OrderRequest request,
            HttpServletRequest httpRequest) {

        String ipAddress = httpRequest.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty()) {
            ipAddress = httpRequest.getRemoteAddr();
        }

        OrderResponse response = orderService.createOrder(request, ipAddress);
        return ResponseEntity.accepted().body(response);
    }
}