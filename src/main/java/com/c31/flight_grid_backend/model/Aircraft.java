package com.c31.flight_grid_backend.model;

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

    private String color;

    private List<Point> points = new ArrayList<>();

    private String aircraftCode;

    private String altitude;

    private String appearanceTime;

    private Double speed;

    private Long createdBy;

    private String createdByUsername;
}