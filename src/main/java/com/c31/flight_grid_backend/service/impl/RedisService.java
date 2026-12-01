package com.c31.flight_grid_backend.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    // Lưu không có TTL
    public <T> void save(String key, T value) {
        redisTemplate.opsForValue().set(
                key,
                serialize(value)
        );
    }

    // Lưu có TTL
    public <T> void save(String key, T value, Duration ttl) {
        redisTemplate.opsForValue().set(
                key,
                serialize(value),
                ttl
        );
    }

    // Chỉ lưu khi key chưa tồn tại
    public <T> boolean saveIfAbsent(String key, T value) {
        return Boolean.TRUE.equals(
                redisTemplate.opsForValue().setIfAbsent(
                        key,
                        serialize(value)
                )
        );
    }

    public <T> boolean saveIfAbsent(
            String key,
            T value,
            Duration ttl
    ) {
        return Boolean.TRUE.equals(
                redisTemplate.opsForValue().setIfAbsent(
                        key,
                        serialize(value),
                        ttl
                )
        );
    }

    public <T> T get(String key, Class<T> type) {
        String json = redisTemplate.opsForValue().get(key);

        if (json == null) {
            return null;
        }

        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Không thể đọc dữ liệu Redis", e
            );
        }
    }

    public boolean delete(String key) {
        return Boolean.TRUE.equals(
                redisTemplate.delete(key)
        );
    }

    public boolean exists(String key) {
        return Boolean.TRUE.equals(
                redisTemplate.hasKey(key)
        );
    }

    public Set<String> scan(String pattern) {

        Set<String> keys = new HashSet<>();

        ScanOptions options = ScanOptions.scanOptions()
                .match(pattern)
                .count(100)
                .build();

        try (Cursor<String> cursor = redisTemplate.scan(options)) {
            while (cursor.hasNext()) {
                keys.add(cursor.next());
            }
        }

        return keys;
    }

    private String serialize(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Không thể chuyển object sang JSON", e
            );
        }
    }
}