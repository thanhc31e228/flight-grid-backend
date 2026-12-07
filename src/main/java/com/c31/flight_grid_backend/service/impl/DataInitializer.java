package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.entity.Role;
import com.c31.flight_grid_backend.entity.User;
import com.c31.flight_grid_backend.entity.UserHasRole;
import com.c31.flight_grid_backend.entity.UserStatus;

import com.c31.flight_grid_backend.repository.RoleRepo;
import com.c31.flight_grid_backend.repository.UserRepo;
import com.c31.flight_grid_backend.repository.UserHasRoleRepo;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Transactional
public class DataInitializer implements CommandLineRunner {

    private final RoleRepo roleRepository;
    private final UserRepo userRepository;
    private final UserHasRoleRepo userHasRoleRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String ADMIN_USERNAME = "c31e228f365";
    @Override
    public void run(String... args) {
        initRole();
        initAdmin();
    }

    // Khởi tạo các role hệ thống
    private void initRole() {
        List<String> roleNames = List.of(
                "sysAdmin",
                "admin",
                "manager",
                "user"
        );

        for (String name : roleNames) {
            if (!roleRepository.existsRoleByName(name)) {
                Role role = new Role();
                role.setName(name);

                roleRepository.save(role);
            }
        }
    }

    // Khởi tạo tài khoản quản trị
    private void initAdmin() {

        // Không tạo lại nếu tài khoản đã tồn tại
        if (userRepository.existsByUsername(ADMIN_USERNAME)) {
            return;
        }



        // Lấy role admin
        Role adminRole = roleRepository.findRoleByName("admin")
                .orElseThrow(() ->
                        new IllegalStateException("Role admin not found")
                );

        // Tạo tài khoản
        User user = new User();

        user.setUsername(ADMIN_USERNAME);
        user.setPassword(passwordEncoder.encode("12345678"));
        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        // Gán role admin cho user
        UserHasRole userHasRole = new UserHasRole();

        userHasRole.setUser(savedUser);
        userHasRole.setRole(adminRole);

        userHasRoleRepository.save(userHasRole);
    }
}