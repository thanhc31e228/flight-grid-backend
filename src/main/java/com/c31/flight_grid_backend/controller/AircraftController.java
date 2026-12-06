package com.c31.flight_grid_backend.controller;

import com.c31.flight_grid_backend.dto.request.UpdateAircraftSpeedRequest;
import com.c31.flight_grid_backend.dto.request.UpdateAircraftStatusRequest;
import com.c31.flight_grid_backend.model.Aircraft;
import com.c31.flight_grid_backend.model.Point;
import com.c31.flight_grid_backend.service.impl.AircraftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aircrafts")
@RequiredArgsConstructor
public class AircraftController {

    private final AircraftService aircraftService;

    // ==================== GET ====================

    @GetMapping
    public ResponseEntity<List<Aircraft>> getAllAircrafts() {

        return ResponseEntity.ok(
                aircraftService.getAllAircrafts()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aircraft> getAircraftById(
            @PathVariable("id") String id
    ) {

        return ResponseEntity.ok(
                aircraftService.getAircraftById(id)
        );
    }

    @GetMapping("/mine")
    public ResponseEntity<List<Aircraft>> getMyAircrafts() {
        return ResponseEntity.ok(
                aircraftService.getMyAircrafts()
        );
    }

    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> existsById(
            @PathVariable("id") String id
    ) {

        return ResponseEntity.ok(
                aircraftService.existsById(id)
        );
    }

    // ==================== ADD AIRCRAFT ====================

    @PostMapping
    public ResponseEntity<Aircraft> addAircraft(
            @RequestBody Aircraft aircraft
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(aircraftService.addAircraft(aircraft));
    }

    // ==================== ADD POINT ====================

    @PostMapping("/{id}/points")
    public ResponseEntity<Aircraft> addPoint(
            @PathVariable("id") String id,
            @RequestBody Point point
    ) {
        return ResponseEntity.ok(
                aircraftService.addPoint(id, point)
        );
    }

    // ==================== UNDO POINT ====================

    // ==================== UNDO POINT ====================

    @DeleteMapping("/{id}/points/last")
    public ResponseEntity<Aircraft> undoPoint(
            @PathVariable("id") String id
    ) {
        Aircraft aircraft = aircraftService.undoPoint(id);

        if (aircraft == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(aircraft);
    }

// ==================== DELETE POINT ====================

    @DeleteMapping("/{id}/points/{index}")
    public ResponseEntity<Aircraft> deletePoint(
            @PathVariable("id") String id,
            @PathVariable("index") int index
    ) {
        Aircraft aircraft = aircraftService.deletePoint(id, index);

        if (aircraft == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(aircraft);
    }

// ==================== CLEAR POINTS ====================

    @DeleteMapping("/{id}/points")
    public ResponseEntity<Void> clearPoints(
            @PathVariable("id") String id
    ) {
        aircraftService.clearPoints(id);

        return ResponseEntity.noContent().build();
    }

// ==================== DELETE AIRCRAFT ====================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAircraft(
            @PathVariable("id") String id
    ) {
        aircraftService.deleteAircraft(id);

        return ResponseEntity.noContent().build();
    }

// ==================== UPDATE SPEED ====================

    @PatchMapping("/{id}/speed")
    public ResponseEntity<Aircraft> updateSpeed(
            @PathVariable("id") String id,
            @RequestBody UpdateAircraftSpeedRequest request
    ) {
        return ResponseEntity.ok(
                aircraftService.updateSpeed(id, request.getSpeed())
        );
    }
    @PatchMapping("/{id}/status")
    public ResponseEntity<Aircraft> updateStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateAircraftStatusRequest request
    ) {
        Aircraft aircraft = aircraftService.updateStatus(
                id,
                request.getStatus()
        );

        return ResponseEntity.ok(aircraft);
    }
}