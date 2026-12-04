package com.c31.flight_grid_backend.service;

import com.c31.flight_grid_backend.dto.request.CreatePlaceRequest;
import com.c31.flight_grid_backend.dto.request.UpdatePlaceRequest;
import com.c31.flight_grid_backend.dto.response.PlaceResponse;

import java.util.List;

public interface IPlaceService {

    List<PlaceResponse> getAllPlaces();

    PlaceResponse getPlaceById(String id);

    PlaceResponse addPlace(CreatePlaceRequest request);

    PlaceResponse updatePlace(
            String id,
            UpdatePlaceRequest request
    );

    void deletePlace(String id);
}