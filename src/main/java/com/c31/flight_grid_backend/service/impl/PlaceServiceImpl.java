package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.common.PlaceEventType;
import com.c31.flight_grid_backend.dto.request.CreatePlaceRequest;
import com.c31.flight_grid_backend.dto.response.PlaceResponse;
import com.c31.flight_grid_backend.entity.Place;
import com.c31.flight_grid_backend.exception.ResourceNotFoundException;
import com.c31.flight_grid_backend.model.PlaceEvent;
import com.c31.flight_grid_backend.repository.PlaceRepo;
import com.c31.flight_grid_backend.service.IPlaceService;
import com.c31.flight_grid_backend.service.IUserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PlaceServiceImpl implements IPlaceService {

    private static final String PLACE_TOPIC = "/topic/places";

    private final PlaceRepo placeRepo;
    private final IUserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    // ==================== GET ALL ====================

    @Override
    public List<PlaceResponse> getAllPlaces() {

        return placeRepo.findAll(
                        Sort.by(Sort.Direction.ASC, "name")
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==================== GET BY ID ====================

    @Override
    public PlaceResponse getPlaceById(String id) {

        return toResponse(findPlaceById(id));
    }

    // ==================== ADD PLACE ====================

    @Override
    @Transactional
    public PlaceResponse addPlace(CreatePlaceRequest request) {

        Long userId = userService.getCurrentUserId();

        validateRequest(request);

        Place place = Place.builder()
                .name(request.getName().trim())
                .phone(
                        request.getPhone() == null
                                ? ""
                                : request.getPhone().trim()
                )
                .lat(request.getLat())
                .lng(request.getLng())
                .build();

        Place savedPlace = placeRepo.save(place);

        PlaceResponse response = toResponse(savedPlace);

        broadcastAfterCommit(
                PlaceEventType.ADD_PLACE,
                response,
                userId
        );

        return response;
    }

    // ==================== DELETE PLACE ====================

    @Override
    @Transactional
    public void deletePlace(String id) {

        Long userId = userService.getCurrentUserId();

        Place place = findPlaceById(id);

        placeRepo.delete(place);

        broadcastAfterCommit(
                PlaceEventType.DELETE_PLACE,
                Map.of("placeId", id),
                userId
        );
    }

    // ==================== FIND PLACE ====================

    private Place findPlaceById(String id) {

        return placeRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy địa điểm: " + id
                        )
                );
    }

    // ==================== VALIDATION ====================

    private void validateRequest(CreatePlaceRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dữ liệu địa điểm không hợp lệ"
            );
        }

        if (request.getName() == null
                || request.getName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tên địa điểm không được để trống"
            );
        }

        if (request.getName().trim().length() > 255) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tên địa điểm không được vượt quá 255 ký tự"
            );
        }

        if (request.getPhone() != null
                && request.getPhone().trim().length() > 30) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Số điện thoại không hợp lệ"
            );
        }

        Double lat = request.getLat();
        Double lng = request.getLng();

        if (lat == null
                || lng == null
                || !Double.isFinite(lat)
                || !Double.isFinite(lng)
                || lat < -90
                || lat > 90
                || lng < -180
                || lng > 180) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tọa độ địa điểm không hợp lệ"
            );
        }
    }

    // ==================== MAPPER ====================

    private PlaceResponse toResponse(Place place) {

        return PlaceResponse.builder()
                .id(place.getId())
                .name(place.getName())
                .phone(place.getPhone())
                .lat(place.getLat())
                .lng(place.getLng())
                .build();
    }

    // ==================== WEBSOCKET ====================

    private <T> void broadcastAfterCommit(
            PlaceEventType type,
            T payload,
            Long userId
    ) {

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        PlaceEvent<T> event = PlaceEvent.<T>builder()
                                .type(type)
                                .payload(payload)
                                .userId(userId)
                                .timestamp(System.currentTimeMillis())
                                .build();

                        try {
                            messagingTemplate.convertAndSend(
                                    PLACE_TOPIC,
                                    event
                            );
                        } catch (Exception e) {
                            log.error(
                                    "Không thể broadcast place event: {}",
                                    type,
                                    e
                            );
                        }
                    }
                }
        );
    }
}