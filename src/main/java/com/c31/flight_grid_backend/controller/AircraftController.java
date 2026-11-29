package com.c31.flight_grid_backend.controller;

import com.c31.flight_grid_backend.service.impl.AircraftService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class AircraftController {

    private final AircraftService aircraftService;

    public AircraftController(
            AircraftService aircraftService) {

        this.aircraftService = aircraftService;
    }

    @MessageMapping("/aircraft")
    public void handleAircraft(
            Map<String, Object> message) {
        System.out.println("message"+message);
        aircraftService.broadcast(message);
    }
}