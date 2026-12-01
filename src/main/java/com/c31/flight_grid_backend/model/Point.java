package com.c31.flight_grid_backend.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Point {

    private double lng;

    private double lat;

    private String appearanceTime;

    private String coordinateGridId;
}