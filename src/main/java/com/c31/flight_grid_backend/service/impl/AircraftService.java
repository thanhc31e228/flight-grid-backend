package com.c31.flight_grid_backend.service.impl;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AircraftService {

    private final SimpMessagingTemplate messagingTemplate;

    public AircraftService(
            SimpMessagingTemplate messagingTemplate) {

        this.messagingTemplate = messagingTemplate;
    }

    public void broadcast(Map<String, Object> message) {
        System.out.println("[BEFORE BROADCAST] " + message);
        messagingTemplate.convertAndSend(
                "/topic/aircraft",
                Optional.ofNullable(message)
        );
        System.out.println("[AFTER BROADCAST]");
    }
}