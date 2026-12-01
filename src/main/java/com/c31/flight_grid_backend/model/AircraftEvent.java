package com.c31.flight_grid_backend.model;


import com.c31.flight_grid_backend.common.AircraftEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AircraftEvent<T> {

    private AircraftEventType type;

    private T payload;

    private Long userId;

    private Long timestamp;
}