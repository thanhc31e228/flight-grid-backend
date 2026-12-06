package com.c31.flight_grid_backend.service;

import com.c31.flight_grid_backend.model.Aircraft;
import com.c31.flight_grid_backend.model.AircraftStatus;

public interface IAircraftService {
    Aircraft updateStatus(
            String aircraftId,
            AircraftStatus status
    );
}
