package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.common.AircraftEventType;
import com.c31.flight_grid_backend.entity.User;
import com.c31.flight_grid_backend.exception.ResourceNotFoundException;
import com.c31.flight_grid_backend.exception.UnauthorizedException;
import com.c31.flight_grid_backend.model.Aircraft;
import com.c31.flight_grid_backend.model.AircraftStatus;
import com.c31.flight_grid_backend.model.Point;
import com.c31.flight_grid_backend.model.AircraftEvent;
import com.c31.flight_grid_backend.repository.AircraftRedisRepository;
import com.c31.flight_grid_backend.service.IAircraftService;
import com.c31.flight_grid_backend.service.IUserService;
import com.c31.flight_grid_backend.utils.AircraftSpeedUtils;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AircraftService implements IAircraftService {

    private static final String AIRCRAFT_TOPIC = "/topic/aircraft";

    private final SimpMessagingTemplate messagingTemplate;
    private final AircraftRedisRepository aircraftRepository;
    private final IUserService userService;
    // ==================== GET ====================

    public List<Aircraft> getAllAircrafts() {

        return aircraftRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Aircraft::getId))
                .toList();
    }

    public Aircraft getAircraftById(String id) {

        Aircraft aircraft = aircraftRepository.findById(id);

        if (aircraft == null) {
            throw new ResourceNotFoundException(
                    "Không tìm thấy aircraft: " + id
            );
        }

        return aircraft;
    }

    public List<Aircraft> getAircraftsByUserId(Long userId) {

        return aircraftRepository.findByCreatedBy(userId)
                .stream()
                .sorted(Comparator.comparing(Aircraft::getId))
                .toList();
    }

    public boolean existsById(String id) {
        return aircraftRepository.existsById(id);
    }

    // ==================== ADD AIRCRAFT ====================

    public synchronized Aircraft addAircraft(Aircraft aircraft) {

        // Lấy người dùng đang đăng nhập
        User user = userService.getCurrentUser();

        if (aircraft.getId() == null
                || aircraft.getId().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ID aircraft không được để trống"
            );
        }

        aircraft.setId(aircraft.getId().trim());

        // Gán thông tin người tạo tại Service
        aircraft.setCreatedBy(user.getId());
        aircraft.setCreatedByUsername(user.getUsername());

        // Gán tên mặc định
        if (aircraft.getName() == null
                || aircraft.getName().isBlank()) {
            aircraft.setName(aircraft.getId());
        }

        // Kiểm tra danh sách point
        if (aircraft.getPoints() == null
                || aircraft.getPoints().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Aircraft phải có ít nhất một point"
            );
        }

        aircraft.getPoints().forEach(this::validatePoint);

        // Tính tốc độ
        recalculateSpeed(aircraft);

        // Lưu Redis
        if (!aircraftRepository.saveIfAbsent(aircraft)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Aircraft đã tồn tại: " + aircraft.getId()
            );
        }

        // Đồng bộ WebSocket
        broadcast(
                AircraftEventType.ADD_AIRCRAFT,
                aircraft,
                user.getId()
        );

        return aircraft;
    }

    // ==================== ADD POINT ====================

    public synchronized Aircraft addPoint(
            String aircraftId,
            Point point
    ) {
        Long userId = userService.getCurrentUserId();

        Aircraft aircraft = getOwnedAircraft(
                aircraftId,
                userId
        );

        validatePoint(point);

        aircraft.getPoints().add(point);

        recalculateSpeed(aircraft);

        aircraftRepository.save(aircraft);

        broadcast(
                AircraftEventType.ADD_POINT,
                Map.of(
                        "aircraftId", aircraftId,
                        "point", point,
                        "speed", aircraft.getSpeed()
                ),
                userId
        );

        return aircraft;
    }
    private void recalculateSpeed(Aircraft aircraft) {
        double speed = AircraftSpeedUtils.calculateSpeed(
                aircraft.getPoints()
        );

        aircraft.setSpeed(speed);
    }
    // ==================== UNDO POINT ====================

    public synchronized Aircraft undoPoint(String aircraftId) {

        Long userId = userService.getCurrentUserId();

        Aircraft aircraft = getOwnedAircraft(aircraftId, userId);

        List<Point> points = aircraft.getPoints();

        if (points.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Máy bay không có point để hoàn tác"
            );
        }

        // Xóa point cuối cùng
        points.remove(points.size() - 1);

        // Không còn point thì xóa luôn aircraft
        if (points.isEmpty()) {
            deleteAircraftInternal(aircraftId, userId);
            return null;
        }

        // Tính lại tốc độ
        recalculateSpeed(aircraft);

        // Lưu Redis
        aircraftRepository.save(aircraft);

        // Đồng bộ WebSocket
        broadcast(
                AircraftEventType.UNDO_POINT,
                Map.of(
                        "aircraftId", aircraftId,
                        "speed", aircraft.getSpeed()
                ),
                userId
        );

        return aircraft;
    }

    // ==================== DELETE POINT ====================

    public synchronized Aircraft deletePoint(
            String aircraftId,
            int pointIndex
    ) {
        Long userId = userService.getCurrentUserId();

        Aircraft aircraft = getOwnedAircraft(aircraftId, userId);

        List<Point> points = aircraft.getPoints();

        if (pointIndex < 0 || pointIndex >= points.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vị trí point không hợp lệ"
            );
        }

        // Xóa point theo index
        points.remove(pointIndex);

        // Không còn point thì xóa aircraft
        if (points.isEmpty()) {
            deleteAircraftInternal(aircraftId, userId);
            return null;
        }

        recalculateSpeed(aircraft);

        aircraftRepository.save(aircraft);

        broadcast(
                AircraftEventType.DELETE_POINT,
                Map.of(
                        "aircraftId", aircraftId,
                        "pointIndex", pointIndex,
                        "speed", aircraft.getSpeed()
                ),
                userId
        );

        return aircraft;
    }

    // ==================== CLEAR POINTS ====================

    public synchronized void clearPoints(String aircraftId) {

        Long userId = userService.getCurrentUserId();

        // Kiểm tra tồn tại và quyền sở hữu
        getOwnedAircraft(aircraftId, userId);

        // Xóa aircraft
        deleteAircraftInternal(aircraftId, userId);
    }
    public synchronized Aircraft updateSpeed(
            String aircraftId,
            Double speed
    ) {
        Long userId = userService.getCurrentUserId();

        if (speed == null
                || !Double.isFinite(speed)
                || speed < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tốc độ không hợp lệ"
            );
        }

        Aircraft aircraft = getOwnedAircraft(aircraftId, userId);

        // Cập nhật tốc độ
        aircraft.setSpeed(speed);

        // Lưu Redis
        aircraftRepository.save(aircraft);

        // Đồng bộ WebSocket
        broadcast(
                AircraftEventType.UPDATE_SPEED,
                Map.of(
                        "aircraftId", aircraftId,
                        "speed", speed
                ),
                userId
        );

        return aircraft;
    }
    // ==================== DELETE AIRCRAFT ====================

    public synchronized void deleteAircraft(String aircraftId) {

        Long userId = userService.getCurrentUserId();

        // Kiểm tra tồn tại và quyền sở hữu
        getOwnedAircraft(aircraftId, userId);

        // Xóa aircraft
        deleteAircraftInternal(aircraftId, userId);
    }
    public List<Aircraft> getMyAircrafts() {

        Long userId = userService.getCurrentUserId();

        return aircraftRepository.findByCreatedBy(userId)
                .stream()
                .sorted(Comparator.comparing(Aircraft::getId))
                .toList();
    }
    // ==================== VALIDATION ====================

    private Aircraft getOwnedAircraft(
            String aircraftId,
            Long userId
    ) {

        Aircraft aircraft = getAircraftById(aircraftId);

        validateOwner(aircraft, userId);

        if (aircraft.getPoints() == null) {
            aircraft.setPoints(new ArrayList<>());
        }

        return aircraft;
    }

    private void validateOwner(
            Aircraft aircraft,
            Long userId
    ) {

        if (aircraft == null) {
            throw new ResourceNotFoundException(
                    "Không tìm thấy dữ liệu aircraft"
            );
        }

        if (userId == null
                || !Objects.equals(aircraft.getCreatedBy(), userId)) {

            throw new UnauthorizedException(
                    "Bạn không có quyền chỉnh sửa aircraft này"
            );
        }
    }

    private void validatePoint(Point point) {

        if (point == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Point không được để trống"
            );
        }

        double lng = point.getLng();
        double lat = point.getLat();

        if (!Double.isFinite(lng)
                || !Double.isFinite(lat)
                || lng < -180
                || lng > 180
                || lat < -90
                || lat > 90) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tọa độ point không hợp lệ"
            );
        }
    }
    private void deleteAircraftInternal(
            String aircraftId,
            Long userId
    ) {
        // Xóa khỏi Redis
        aircraftRepository.deleteById(aircraftId);

        // Thông báo cho tất cả client
        broadcast(
                AircraftEventType.DELETE_AIRCRAFT,
                Map.of(
                        "aircraftId", aircraftId
                ),
                userId
        );
    }
    // ==================== WEBSOCKET ====================

    private <T> void broadcast(
            AircraftEventType type,
            T payload,
            Long userId
    ) {

        AircraftEvent<T> event = new AircraftEvent<>(
                type,
                payload,
                userId,
                System.currentTimeMillis()
        );

        messagingTemplate.convertAndSend(
                AIRCRAFT_TOPIC,
                event
        );
    }

    @Override
    public Aircraft updateStatus(
            String aircraftId,
            AircraftStatus status
    ) {
        if (status == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Trạng thái không hợp lệ"
            );
        }

        // Lấy máy bay và kiểm tra quyền sở hữu
        Aircraft aircraft = getOwnedAircraft(aircraftId, userService.getCurrentUserId());

        if (aircraft.getPoints() == null
                || aircraft.getPoints().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tốp chưa có tọa độ"
            );
        }

        aircraft.setStatus(status);

        aircraftRepository.save(aircraft);

        // Phát WebSocket
//        publishAircraftEvent(
//                "UPDATE_AIRCRAFT_STATUS",
//                Map.of(
//                        "aircraftId", aircraftId,
//                        "status", status.name()
//                )
//        );
        messagingTemplate.convertAndSend(
                AIRCRAFT_TOPIC,
                new AircraftEvent<>(
                        AircraftEventType.UPDATE_AIRCRAFT_STATUS,
                        Map.of(
                                "aircraftId", aircraftId,
                                "status", status.name()
                        ),
                        userService.getCurrentUserId(),
                        System.currentTimeMillis()
                )
        );

        return aircraft;
    }
}