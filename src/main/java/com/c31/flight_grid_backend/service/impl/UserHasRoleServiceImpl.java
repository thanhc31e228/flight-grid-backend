package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.entity.Role;
import com.c31.flight_grid_backend.entity.User;
import com.c31.flight_grid_backend.entity.UserHasRole;
import com.c31.flight_grid_backend.repository.UserHasRoleRepo;
import com.c31.flight_grid_backend.service.IUserHasRoleService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Transactional
@Slf4j(topic = "USER-HAS-ROLE-SERVICE")
@Service
public class UserHasRoleServiceImpl implements IUserHasRoleService {
    private final UserHasRoleRepo userHasRoleRepo;

    @Override
    public UserHasRole saveUserHasRole(User user, Role role) {
        UserHasRole userHasRole = new UserHasRole();
        userHasRole.setUser(user);
        userHasRole.setRole(role);
        return userHasRoleRepo.save(userHasRole);
    }
}
