package com.c31.flight_grid_backend.service;

import com.c31.flight_grid_backend.entity.Role;

public interface IRoleService {
    Role findRoleByName(String name);
}
