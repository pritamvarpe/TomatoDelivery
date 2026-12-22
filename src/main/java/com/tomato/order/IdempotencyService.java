package com.tomato.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
public class IdempotencyService {

    private static final String PREFIX = "idempotency:order:";
    private static final Duration TTL = Duration.ofHours(24);

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public IdempotencyService(RedisTemplate<String, String> redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public Optional<OrderResponse> get(String key) {
        String cached = redisTemplate.opsForValue().get(PREFIX + key);
        if (cached == null) return Optional.empty();
        try {
            return Optional.of(objectMapper.readValue(cached, OrderResponse.class));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public void store(String key, OrderResponse response) {
        try {
            redisTemplate.opsForValue().set(PREFIX + key,
                    objectMapper.writeValueAsString(response), TTL);
        } catch (Exception ignored) {}
    }
}
