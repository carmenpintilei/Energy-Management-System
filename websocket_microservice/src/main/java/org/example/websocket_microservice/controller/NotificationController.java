package org.example.websocket_microservice.controller;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    public NotificationController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }
    
    @GetMapping("/test")
    public Map<String, String> testNotification() {
        Map<String, Object> testAlert = new HashMap<>();
        testAlert.put("deviceId", "test-device-123");
        testAlert.put("actualConsumption", 200.0);
        testAlert.put("maxConsumption", 150.0);
        testAlert.put("timestamp", LocalDateTime.now().toString());
        testAlert.put("message", "Test overconsumption alert");
        
        messagingTemplate.convertAndSend("/topic/overconsumption", (Object) testAlert);
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "Test notification sent");
        response.put("topic", "/topic/overconsumption");
        return response;
    }
    
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "websocket_microservice");
        return response;
    }
}
