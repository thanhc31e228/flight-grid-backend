package com.c31.flight_grid_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Aircraft {

    private String id;

    private String name;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AircraftStatus status = AircraftStatus.ACTIVE;
    private String color;

    private List<Point> points = new ArrayList<>();

    private String aircraftCode;

    private String altitude;

    private String appearanceTime;

    private Double speed;

    private Long createdBy;

    private String createdByUsername;
}