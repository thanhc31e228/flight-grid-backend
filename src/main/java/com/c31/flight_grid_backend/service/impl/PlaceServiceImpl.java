
package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.common.PlaceEventType;
import com.c31.flight_grid_backend.dto.request.CreatePlaceRequest;
import com.c31.flight_grid_backend.dto.request.UpdatePlaceRequest;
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

        if (request == null) {
            throw badRequest("Dữ liệu địa điểm không hợp lệ");
        }

        validateRequest(
                request.getName(),
                request.getLocationName(),
                request.getCommander(),
                request.getPhone(),
                request.getLat(),
                request.getLng()
        );

        Place place = Place.builder()
                .name(request.getName().trim())
                .locationName(request.getLocationName().trim())
                .commander(trimOrEmpty(request.getCommander()))
                .phone(trimOrEmpty(request.getPhone()))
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

    // ==================== UPDATE PLACE ====================

    @Override
    @Transactional
    public PlaceResponse updatePlace(
            String id,
            UpdatePlaceRequest request
    ) {

        Long userId = userService.getCurrentUserId();

        if (request == null) {
            throw badRequest("Dữ liệu cập nhật không hợp lệ");
        }

        validateRequest(
                request.getName(),
                request.getLocationName(),
                request.getCommander(),
                request.getPhone(),
                request.getLat(),
                request.getLng()
        );

        // Tìm địa điểm hiện tại
        Place place = findPlaceById(id);

        // Cập nhật toàn bộ thuộc tính, ngoại trừ ID
        place.setName(request.getName().trim());

        place.setLocationName(
                request.getLocationName().trim()
        );

        place.setCommander(
                trimOrEmpty(request.getCommander())
        );

        place.setPhone(
                trimOrEmpty(request.getPhone())
        );

        place.setLat(request.getLat());

        place.setLng(request.getLng());

        // Không gọi place.setId()

        Place savedPlace = placeRepo.save(place);

        PlaceResponse response = toResponse(savedPlace);

        // Thông báo cho các máy đang kết nối WebSocket
        broadcastAfterCommit(
                PlaceEventType.UPDATE_PLACE,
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

    private void validateRequest(
            String name,
            String locationName,
            String commander,
            String phone,
            Double lat,
            Double lng
    ) {

        // Tên hiển thị
        if (name == null || name.isBlank()) {
            throw badRequest(
                    "Tên hiển thị không được để trống"
            );
        }

        if (name.trim().length() > 255) {
            throw badRequest(
                    "Tên hiển thị không được vượt quá 255 ký tự"
            );
        }

        // Tên địa điểm đầy đủ
        if (locationName == null || locationName.isBlank()) {
            throw badRequest(
                    "Tên địa điểm không được để trống"
            );
        }

        if (locationName.trim().length() > 255) {
            throw badRequest(
                    "Tên địa điểm không được vượt quá 255 ký tự"
            );
        }

        // Người chỉ huy
        if (commander != null
                && commander.trim().length() > 255) {

            throw badRequest(
                    "Tên người chỉ huy không được vượt quá 255 ký tự"
            );
        }

        // Số điện thoại
        if (phone != null
                && phone.trim().length() > 30) {

            throw badRequest(
                    "Số điện thoại không hợp lệ"
            );
        }

        // Tọa độ
        if (lat == null
                || lng == null
                || !Double.isFinite(lat)
                || !Double.isFinite(lng)
                || lat < -90
                || lat > 90
                || lng < -180
                || lng > 180) {

            throw badRequest(
                    "Tọa độ địa điểm không hợp lệ"
            );
        }
    }

    // ==================== HELPERS ====================

    private String trimOrEmpty(String value) {

        return value == null ? "" : value.trim();
    }

    private ResponseStatusException badRequest(
            String message
    ) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    // ==================== MAPPER ====================

    private PlaceResponse toResponse(Place place) {

        return PlaceResponse.builder()
                .id(place.getId())
                .name(place.getName())
                .locationName(
                        trimOrEmpty(place.getLocationName())
                )
                .commander(
                        trimOrEmpty(place.getCommander())
                )
                .phone(trimOrEmpty(place.getPhone()))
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

                        PlaceEvent<T> event =
                                PlaceEvent.<T>builder()
                                        .type(type)
                                        .payload(payload)
                                        .userId(userId)
                                        .timestamp(
                                                System.currentTimeMillis()
                                        )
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
