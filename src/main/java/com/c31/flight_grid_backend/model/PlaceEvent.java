package com.c31.flight_grid_backend.model;

import com.c31.flight_grid_backend.common.PlaceEventType;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceEvent<T> {

    private PlaceEventType type;

    private T payload;

    private Long userId;

    private Long timestamp;
}