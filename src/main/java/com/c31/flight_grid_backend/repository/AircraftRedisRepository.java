package com.c31.flight_grid_backend.repository;

import com.c31.flight_grid_backend.model.Aircraft;
import com.c31.flight_grid_backend.service.impl.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

@Repository
@RequiredArgsConstructor
public class AircraftRedisRepository {

    private static final String KEY_PREFIX = "aircraft:";

    private final RedisService redisService;

    private String buildKey(String id) {
        return KEY_PREFIX + id;
    }

    // Thêm mới hoặc cập nhật
    public Aircraft save(Aircraft aircraft) {

        redisService.save(
                buildKey(aircraft.getId()),
                aircraft
        );

        return aircraft;
    }

    // Chỉ thêm mới nếu ID chưa tồn tại
    public boolean saveIfAbsent(Aircraft aircraft) {

        return redisService.saveIfAbsent(
                buildKey(aircraft.getId()),
                aircraft
        );
    }

    public Aircraft findById(String id) {

        return redisService.get(
                buildKey(id),
                Aircraft.class
        );
    }

    public List<Aircraft> findAll() {

        return redisService.scan(KEY_PREFIX + "*")
                .stream()
                .map(key -> redisService.get(
                        key,
                        Aircraft.class
                ))
                .filter(Objects::nonNull)
                .toList();
    }

    public List<Aircraft> findByCreatedBy(Long userId) {

        return findAll()
                .stream()
                .filter(aircraft -> Objects.equals(
                        aircraft.getCreatedBy(),
                        userId
                ))
                .toList();
    }

    public boolean existsById(String id) {
        return redisService.exists(buildKey(id));
    }

    public boolean deleteById(String id) {
        return redisService.delete(buildKey(id));
    }
}