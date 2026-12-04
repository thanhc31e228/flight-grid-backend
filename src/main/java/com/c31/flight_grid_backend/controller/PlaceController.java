
package com.c31.flight_grid_backend.controller;

import com.c31.flight_grid_backend.dto.request.CreatePlaceRequest;
import com.c31.flight_grid_backend.dto.request.UpdatePlaceRequest;
import com.c31.flight_grid_backend.dto.response.PlaceResponse;
import com.c31.flight_grid_backend.service.IPlaceService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/places")
@RequiredArgsConstructor
public class PlaceController {

    private final IPlaceService placeService;

    // ==================== GET ALL ====================

    @GetMapping
    public ResponseEntity<List<PlaceResponse>> getAllPlaces() {

        return ResponseEntity.ok(
                placeService.getAllPlaces()
        );
    }

    // ==================== GET BY ID ====================

    @GetMapping("/{id}")
    public ResponseEntity<PlaceResponse> getPlaceById(
            @PathVariable("id") String id
    ) {

        return ResponseEntity.ok(
                placeService.getPlaceById(id)
        );
    }

    // ==================== ADD PLACE ====================

    @PostMapping
    public ResponseEntity<PlaceResponse> addPlace(
            @RequestBody CreatePlaceRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(placeService.addPlace(request));
    }

    // ==================== UPDATE PLACE ====================

    @PutMapping("/{id}")
    public ResponseEntity<PlaceResponse> updatePlace(
            @PathVariable("id") String id,
            @RequestBody UpdatePlaceRequest request
    ) {

        return ResponseEntity.ok(
                placeService.updatePlace(id, request)
        );
    }

    // ==================== DELETE PLACE ====================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlace(
            @PathVariable("id") String id
    ) {

        placeService.deletePlace(id);

        return ResponseEntity.noContent().build();
    }
}
