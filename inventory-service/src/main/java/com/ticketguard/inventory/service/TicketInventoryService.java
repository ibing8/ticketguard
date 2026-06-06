package com.ticketguard.inventory.service;

import com.ticketguard.inventory.model.TicketRequest;
import com.ticketguard.inventory.model.TicketResponse;
import com.ticketguard.inventory.strategy.ValidationStrategy;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TicketInventoryService {

    private final List<ValidationStrategy> validators;
    private final TicketLockingService lockingService;

    public TicketInventoryService(List<ValidationStrategy> validators, TicketLockingService lockingService) {
        this.validators = validators;
        this.lockingService = lockingService;
    }

    public TicketResponse processReservation(TicketRequest request) {
        boolean isValid = validators.stream().allMatch(strategy -> strategy.validate(request));

        if (!isValid) {
            return new TicketResponse(false, "Pesanan ditolak oleh sistem keamanan.", request.ticketId());
        }

        boolean isLocked = lockingService.lockAndDecrement(request.ticketId());

        if (isLocked) {
            return new TicketResponse(true, "Tiket berhasil diamankan. Lanjutkan ke pembayaran.", request.ticketId());
        } else {
            return new TicketResponse(false, "Mohon maaf, tiket sudah terjual habis.", request.ticketId());
        }
    }
}