package com.c31.flight_grid_backend.service;

import com.c31.flight_grid_backend.dto.request.UpdateGridLabelRequest;
import com.c31.flight_grid_backend.dto.response.GridLabelResponse;

public interface IGridLabelService {

    GridLabelResponse getGridLabels();

    GridLabelResponse updateGridLabels(
            UpdateGridLabelRequest request
    );
}