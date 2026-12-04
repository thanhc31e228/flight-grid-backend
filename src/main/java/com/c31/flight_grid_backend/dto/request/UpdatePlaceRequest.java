package com.c31.flight_grid_backend.dto.request;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePlaceRequest {

    private String name;

    private String locationName;

    private String commander;

    private String phone;

    private Double lat;

    private Double lng;
}