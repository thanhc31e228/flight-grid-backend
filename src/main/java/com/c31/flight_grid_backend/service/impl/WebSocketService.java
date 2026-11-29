package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.dto.response.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;



@Service
@RequiredArgsConstructor
public class WebSocketService {
    private final SimpMessagingTemplate messagingTemplate;

    public void sendUploadError(String userEmail, String message) {
        messagingTemplate.convertAndSendToUser(userEmail, "/topic/upload-failure", new WebSocketMessage("ERROR", message));
    }
}
