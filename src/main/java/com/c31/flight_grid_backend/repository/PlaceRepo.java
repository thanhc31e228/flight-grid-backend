package com.c31.flight_grid_backend.repository;

import com.c31.flight_grid_backend.entity.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlaceRepo extends JpaRepository<Place, String> {
}