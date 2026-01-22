package org.example.websocket_microservice.service;

import org.example.websocket_microservice.rabbitmq.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NotificationConsumer {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationConsumer(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.OVERCONSUMPTION_QUEUE)
    public void consumeOverconsumptionAlert(Map<String, Object> alert) {
        System.out.println("[WEBSOCKET] Received overconsumption alert: " + alert.get("deviceId"));

        // Broadcast to all connected WebSocket clients
        messagingTemplate.convertAndSend("/topic/overconsumption", (Object) alert);

        System.out.println("[WEBSOCKET] Broadcasted alert to /topic/overconsumption");
    }
}
