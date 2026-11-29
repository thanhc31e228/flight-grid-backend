package com.c31.flight_grid_backend.repository;

import com.c31.flight_grid_backend.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepo extends JpaRepository<Role,Long> {
    boolean existsRoleByName(String name);
    Optional<Role> findRoleByName(String name);
}
