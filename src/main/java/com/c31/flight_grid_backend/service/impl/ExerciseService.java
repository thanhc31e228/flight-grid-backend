package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.common.ExerciseEventType;
import com.c31.flight_grid_backend.model.ExerciseEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.security.Principal;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExerciseService {

    private static final String EXERCISE_TOPIC =
            "/topic/exercise";

    private final SimpMessagingTemplate messagingTemplate;

    public void shareExercise(
            ExerciseEvent event,
            Principal principal
    ) {

        if (principal == null) {
            throw new SecurityException(
                    "Người dùng chưa đăng nhập"
            );
        }

        validateEvent(event);

        event.setUsername(principal.getName());
        event.setTimestamp(System.currentTimeMillis());

        log.info(
                "[EXERCISE RECEIVE] type={}, sessionId={}, aircraftId={}, pointIndex={}",
                event.getType(),
                event.getSessionId(),
                event.getAircraftId(),
                event.getPointIndex()
        );

        messagingTemplate.convertAndSend(
                EXERCISE_TOPIC,
                event
        );

        log.info(
                "[EXERCISE BROADCAST] type={}, aircraftId={}, pointIndex={}",
                event.getType(),
                event.getAircraftId(),
                event.getPointIndex()
        );
    }

    private void validateEvent(ExerciseEvent event) {

        if (event == null || event.getType() == null) {
            throw new IllegalArgumentException(
                    "Exercise event không hợp lệ"
            );
        }

        if (isBlank(event.getSenderId())
                || isBlank(event.getSessionId())
                || isBlank(event.getExerciseId())) {

            throw new IllegalArgumentException(
                    "Thiếu thông tin phiên bài tập"
            );
        }

        if (event.getType() == ExerciseEventType.POINT) {

            if (isBlank(event.getAircraftId())
                    || event.getAircraft() == null
                    || event.getPoint() == null
                    || event.getPointIndex() == null
                    || event.getPointIndex() < 0) {

                throw new IllegalArgumentException(
                        "Dữ liệu point không hợp lệ"
                );
            }
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}