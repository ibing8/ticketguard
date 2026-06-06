package com.ticketguard.order.service;

import com.ticketguard.order.event.OrderRequestedEvent;
import com.ticketguard.order.messaging.OrderEventPublisher;
import com.ticketguard.order.model.dto.OrderRequest;
import com.ticketguard.order.model.dto.OrderResponse;
import com.ticketguard.order.model.entity.OrderDocument;
import com.ticketguard.order.model.entity.OrderStatus;
import com.ticketguard.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderProcessingService {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher eventPublisher;

    public OrderResponse createOrder(OrderRequest request, String ipAddress) {
        OrderDocument newOrder = OrderDocument.builder()
                .userId(request.userId())
                .ticketId(request.ticketId())
                .amount(request.amount())
                .status(OrderStatus.PENDING_VALIDATION)
                .build();
        OrderDocument savedOrder = orderRepository.save(newOrder);

        OrderRequestedEvent event = new OrderRequestedEvent(
                savedOrder.getId(),
                savedOrder.getUserId(),
                savedOrder.getTicketId(),
                savedOrder.getAmount(),
                ipAddress
        );

        eventPublisher.publish(event);

        return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getStatus().name(),
                "Pesanan diterima dan sedang dalam antrian verifikasi keamanan."
        );
    }
}