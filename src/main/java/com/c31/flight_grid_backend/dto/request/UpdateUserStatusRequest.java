package com.c31.flight_grid_backend.dto.request;

import com.c31.flight_grid_backend.entity.UserStatus;

public record UpdateUserStatusRequest(
        UserStatus status
) {
}