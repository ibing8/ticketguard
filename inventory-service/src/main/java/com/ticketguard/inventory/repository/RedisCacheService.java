package com.ticketguard.inventory.repository;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RedisCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String STOCK_PREFIX = "TICKET_STOCK:";

    public RedisCacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void initializeStock(String ticketId, int initialStock) {
        redisTemplate.opsForValue().set(STOCK_PREFIX + ticketId, String.valueOf(initialStock));
    }

    public int getTicketStock(String ticketId) {
        Object stock = redisTemplate.opsForValue().get(STOCK_PREFIX + ticketId);
        return stock != null ? Integer.parseInt(stock.toString()) : 0;
    }

    public Long decrementStock(String ticketId) {
        return redisTemplate.opsForValue().decrement(STOCK_PREFIX + ticketId);
    }

    public void restoreStock(String ticketId) {
        redisTemplate.opsForValue().increment(STOCK_PREFIX + ticketId);
    }
}