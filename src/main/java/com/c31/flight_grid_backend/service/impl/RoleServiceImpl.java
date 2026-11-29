package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.entity.Role;
import com.c31.flight_grid_backend.exception.ResourceNotFoundException;
import com.c31.flight_grid_backend.repository.RoleRepo;
import com.c31.flight_grid_backend.service.IRoleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j(topic = "ROLE_SERVICE")
public class RoleServiceImpl implements IRoleService {
    private final RoleRepo roleRepo;

    @Override
    public Role findRoleByName(String name) {
        return roleRepo.findRoleByName(name).orElseThrow(() -> {
            log.error("Role not found, name: {}", name);
            return new ResourceNotFoundException("Role not found");
        });
    }
}
