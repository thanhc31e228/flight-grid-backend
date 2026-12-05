package com.c31.flight_grid_backend.model;

import com.c31.flight_grid_backend.common.ExerciseEventType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseEvent {

    private ExerciseEventType type;

    private String senderId;

    private String sessionId;

    private String exerciseId;

    private String aircraftId;

    private Map<String, Object> aircraft;

    private Point point;

    private Integer pointIndex;

    private String username;

    private Long timestamp;
    private Long startOffset;

    private Long elapsedMs;
}