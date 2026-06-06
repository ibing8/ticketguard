package com.ticketguard.inventory.controller;

import com.ticketguard.inventory.model.TicketRequest;
import com.ticketguard.inventory.model.TicketResponse;
import com.ticketguard.inventory.service.TicketInventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final TicketInventoryService inventoryService;

    public InventoryController(TicketInventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/reserve")
    public ResponseEntity<TicketResponse> reserveTicket(@RequestBody TicketRequest request) {
        TicketResponse response = inventoryService.processReservation(request);

        if (response.success()) {
            return ResponseEntity.ok(response);
        } else if (response.message().contains("keamanan")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
    }
}