package com.c31.flight_grid_backend.repository;

import com.c31.flight_grid_backend.entity.GridLabel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GridLabelRepo
        extends JpaRepository<GridLabel, Long> {
}