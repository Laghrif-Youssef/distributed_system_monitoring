package com.serre.server.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Diffuse les notifications temps réel (alertes, inactivité, interventions) via WebSocket STOMP.
 */
@Service
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public NotificationService(@Autowired(required = false) SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notify(String eventType, String serreId, String message) {
        if (messagingTemplate == null) return;
        Map<String, Object> payload = Map.of(
                "type", eventType,
                "serreId", serreId != null ? serreId : "",
                "message", message != null ? message : "",
                "timestamp", LocalDateTime.now().toString()
        );
        messagingTemplate.convertAndSend("/topic/notifications", payload);
    }
}
