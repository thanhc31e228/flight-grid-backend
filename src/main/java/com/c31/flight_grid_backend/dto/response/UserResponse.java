package com.c31.flight_grid_backend.dto.response;

import com.c31.flight_grid_backend.entity.User;
import com.c31.flight_grid_backend.entity.UserStatus;
import com.c31.flight_grid_backend.entity.UserHasRole;
import com.c31.flight_grid_backend.entity.Role;

import java.util.Date;
import java.util.List;

public record UserResponse(
        Long userId,
        String username,
        List<String> roles,
        UserStatus status,
        Date createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRoles()
                        .stream()
                        .map(UserHasRole::getRole)
                        .map(Role::getName)
                        .distinct()
                        .sorted()
                        .toList(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}