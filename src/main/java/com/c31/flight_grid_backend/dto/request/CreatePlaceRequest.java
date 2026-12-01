package com.c31.flight_grid_backend.dto.request;

import lombok.Data;

@Data
public class CreatePlaceRequest {

    private String name;

    private String phone;

    private Double lat;

    private Double lng;
}