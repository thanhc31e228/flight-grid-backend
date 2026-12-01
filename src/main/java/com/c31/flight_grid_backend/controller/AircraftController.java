package com.c31.flight_grid_backend.controller;

import com.c31.flight_grid_backend.dto.request.UpdateAircraftSpeedRequest;
import com.c31.flight_grid_backend.entity.User;
import com.c31.flight_grid_backend.model.Aircraft;
import com.c31.flight_grid_backend.model.Point;
import com.c31.flight_grid_backend.repository.UserRepo;
import com.c31.flight_grid_backend.service.impl.AircraftService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/aircrafts")
@RequiredArgsConstructor
public class AircraftController {

    private final AircraftService aircraftService;
    private final UserRepo userRepository;

    // ==================== GET ====================

    @GetMapping
    public ResponseEntity<List<Aircraft>> getAllAircrafts() {

        return ResponseEntity.ok(
                aircraftService.getAllAircrafts()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aircraft> getAircraftById(
            @PathVariable String id
    ) {

        return ResponseEntity.ok(
                aircraftService.getAircraftById(id)
        );
    }

    @GetMapping("/mine")
    public ResponseEntity<List<Aircraft>> getMyAircrafts(
            Principal principal
    ) {

        return ResponseEntity.ok(
                aircraftService.getAircraftsByUserId(
                        getCurrentUserId(principal)
                )
        );
    }

    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> existsById(
            @PathVariable String id
    ) {

        return ResponseEntity.ok(
                aircraftService.existsById(id)
        );
    }

    // ==================== ADD AIRCRAFT ====================

    @PostMapping
    public ResponseEntity<Aircraft> addAircraft(
            @RequestBody Aircraft aircraft,
            Principal principal
    ) {

        Aircraft result = aircraftService.addAircraft(
                aircraft,
                getCurrentUserId(principal),
                getCurrentUser(principal).getUsername()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(result);
    }

    // ==================== ADD POINT ====================

    @PostMapping("/{id}/points")
    public ResponseEntity<Aircraft> addPoint(
            @PathVariable String id,
            @RequestBody Point point,
            Principal principal
    ) {

        return ResponseEntity.ok(
                aircraftService.addPoint(
                        id,
                        point,
                        getCurrentUserId(principal)
                )
        );
    }

    // ==================== UNDO POINT ====================

    @DeleteMapping("/{id}/points/last")
    public ResponseEntity<Aircraft> undoPoint(
            @PathVariable("id") String id,
            Principal principal
    ) {
        Aircraft aircraft = aircraftService.undoPoint(
                id,
                getCurrentUserId(principal)
        );

        if (aircraft == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(aircraft);
    }

    @DeleteMapping("/{id}/points/{index}")
    public ResponseEntity<Aircraft> deletePoint(
            @PathVariable("id") String id,
            @PathVariable("index") int index,
            Principal principal
    ) {
        Aircraft aircraft = aircraftService.deletePoint(
                id,
                index,
                getCurrentUserId(principal)
        );

        if (aircraft == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(aircraft);
    }

    @DeleteMapping("/{id}/points")
    public ResponseEntity<Void> clearPoints(
            @PathVariable("id") String id,
            Principal principal
    ) {
        aircraftService.clearPoints(
                id,
                getCurrentUserId(principal)
        );

        return ResponseEntity.noContent().build();
    }

    // ==================== DELETE AIRCRAFT ====================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAircraft(
            @PathVariable String id,
            Principal principal
    ) {

        aircraftService.deleteAircraft(
                id,
                getCurrentUserId(principal)
        );

        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/{id}/speed")
    public ResponseEntity<Aircraft> updateSpeed(
            @PathVariable("id") String id,
            @RequestBody UpdateAircraftSpeedRequest request,
            Principal principal
    ) {
        Long userId = getCurrentUserId(principal);

        Aircraft aircraft = aircraftService.updateSpeed(
                id,
                request.getSpeed(),
                userId
        );

        return ResponseEntity.ok(aircraft);
    }
    // ==================== CURRENT USER ====================

    private User getCurrentUser(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Bạn chưa đăng nhập"
            );
        }

        return userRepository
                .findByUsername(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Không tìm thấy người dùng"
                ));
    }

    private Long getCurrentUserId(Principal principal) {
        return getCurrentUser(principal).getId();
    }
}