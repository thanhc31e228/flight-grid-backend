package com.c31.flight_grid_backend.service;

import com.c31.flight_grid_backend.entity.Role;
import com.c31.flight_grid_backend.entity.User;
import com.c31.flight_grid_backend.entity.UserHasRole;

public interface IUserHasRoleService {
    UserHasRole saveUserHasRole(User user, Role role);
}
