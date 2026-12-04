package com.c31.flight_grid_backend.controller;

import com.c31.flight_grid_backend.model.ExerciseEvent;
import com.c31.flight_grid_backend.service.impl.ExerciseService;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ExerciseWebSocketController {

    private final ExerciseService exerciseService;

    @MessageMapping("/exercise/share")
    public void shareExercise(
            @Payload ExerciseEvent event,
            Principal principal
    ) {

        exerciseService.shareExercise(
                event,
                principal
        );
    }
}