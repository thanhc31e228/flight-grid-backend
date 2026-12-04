package com.c31.flight_grid_backend.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseSessionState {

    private String exerciseId;

    // idle, playing, paused, completed
    private String status;

    // Thời gian đã phát (milliseconds)
    private Long elapsedTime;

    // Tốc độ phát: 1x, 2x, 5x, 10x
    private Double speedMultiplier;

    // Thời điểm frontend gửi trạng thái
    private Long serverTime;

    // Phiên bản trạng thái
    private Long version;
}