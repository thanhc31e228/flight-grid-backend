package com.c31.flight_grid_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AircraftRequest {

    @NotBlank
    private String id;

    private String name;

    private String color;

    private String aircraftCode;

    private String altitude;

    private String appearanceTime;

    private Double speed;
}