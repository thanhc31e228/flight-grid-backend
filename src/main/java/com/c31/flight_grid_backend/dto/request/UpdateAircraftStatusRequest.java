package com.c31.flight_grid_backend.dto.request;

import com.c31.flight_grid_backend.model.AircraftStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAircraftStatusRequest {

    @NotNull(message = "Trạng thái không được để trống")
    private AircraftStatus status;
}