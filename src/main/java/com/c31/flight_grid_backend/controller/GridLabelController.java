package com.c31.flight_grid_backend.controller;

import com.c31.flight_grid_backend.dto.request.UpdateGridLabelRequest;
import com.c31.flight_grid_backend.dto.response.GridLabelResponse;
import com.c31.flight_grid_backend.service.IGridLabelService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/grid-labels")
@RequiredArgsConstructor
public class GridLabelController {

    private final IGridLabelService gridLabelService;

    // ==================== GET ====================

    @GetMapping
    public ResponseEntity<GridLabelResponse> getGridLabels() {

        return ResponseEntity.ok(
                gridLabelService.getGridLabels()
        );
    }

    // ==================== UPDATE ====================

    @PutMapping
    public ResponseEntity<GridLabelResponse> updateGridLabels(
            @RequestBody UpdateGridLabelRequest request
    ) {

        return ResponseEntity.ok(
                gridLabelService.updateGridLabels(request)
        );
    }
}