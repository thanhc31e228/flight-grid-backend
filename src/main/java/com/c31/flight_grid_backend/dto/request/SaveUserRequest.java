package com.c31.flight_grid_backend.dto.request;

import com.c31.flight_grid_backend.entity.UserStatus;

import java.util.List;

public record SaveUserRequest(
        String username,
        String password,
        List<String> roles,
        UserStatus status
) {
}