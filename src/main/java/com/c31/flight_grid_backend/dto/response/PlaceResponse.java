package com.c31.flight_grid_backend.dto.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceResponse {

    private String id;

    private String name;

    private String locationName;

    private String commander;

    private String phone;

    private Double lat;

    private Double lng;
}