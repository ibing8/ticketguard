package com.ticketguard.inventory.service;

import com.ticketguard.inventory.repository.RedisCacheService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.UUID;

@Service
public class TicketLockingService {

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisCacheService cacheService;
    private final DefaultRedisScript<Long> unlockScript;

    public TicketLockingService(StringRedisTemplate stringRedisTemplate, RedisCacheService cacheService) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.cacheService = cacheService;

        this.unlockScript = new DefaultRedisScript<>();
        this.unlockScript.setScriptText(
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                        "return redis.call('del', KEYS[1]) " +
                        "else " +
                        "return 0 " +
                        "end"
        );
        this.unlockScript.setResultType(Long.class);
    }

    public boolean lockAndDecrement(String ticketId) {
        String lockKey = "LOCK:TICKET:" + ticketId;
        String lockValue = UUID.randomUUID().toString();
        boolean isLocked = false;

        try {
            long startTime = System.currentTimeMillis();
            long maxWaitTimeMillis = 2000;

            while ((System.currentTimeMillis() - startTime) < maxWaitTimeMillis) {
                Boolean success = stringRedisTemplate.opsForValue()
                        .setIfAbsent(lockKey, lockValue, Duration.ofSeconds(180));

                if (Boolean.TRUE.equals(success)) {
                    isLocked = true;
                    break;
                }
                Thread.sleep(Duration.ofMillis(50));
            }

            if (isLocked) {
                Long remainingStock = cacheService.decrementStock(ticketId);
                if (remainingStock >= 0) {
                    return true;
                } else {
                    cacheService.restoreStock(ticketId);
                    return false;
                }
            }
            return false;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            if (isLocked) {
                stringRedisTemplate.execute(
                        unlockScript,
                        Collections.singletonList(lockKey),
                        lockValue
                );
            }
        }
    }
}