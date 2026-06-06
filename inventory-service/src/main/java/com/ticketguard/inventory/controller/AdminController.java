package com.ticketguard.inventory.controller;

import com.ticketguard.inventory.repository.RedisCacheService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/inventory")
public class AdminController {

    private final RedisCacheService cacheService;

    public AdminController(RedisCacheService cacheService) {
        this.cacheService = cacheService;
    }

    @PostMapping("/warmup/{ticketId}")
    public ResponseEntity<String> warmupCache(@PathVariable String ticketId, @RequestParam int stock) {
        cacheService.initializeStock(ticketId, stock);
        return ResponseEntity.ok("Cache berhasil dipanaskan. Stok " + stock + " siap untuk Flash Sale!");
    }
}