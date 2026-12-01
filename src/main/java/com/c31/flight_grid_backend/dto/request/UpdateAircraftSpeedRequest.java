package com.c31.flight_grid_backend.dto.request;


import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAircraftSpeedRequest {

    private Double speed;
}