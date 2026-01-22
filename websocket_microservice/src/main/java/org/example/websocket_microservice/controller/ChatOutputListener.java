package org.example.websocket_microservice.controller;

import org.example.websocket_microservice.dtos.ChatDTO;
import org.example.websocket_microservice.rabbitmq.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class ChatOutputListener {
    private final SimpMessagingTemplate messagingTemplate;

    public ChatOutputListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.CHAT_OUTPUT_QUEUE)
    public void handleChatMessage(ChatDTO message) {
        System.out.println(" [RabbitMQ] Received from chat_output_queue: " + message.getContent());

        String recipientId = message.getRecipientId();
        String senderId = message.getSenderId();

        // Send to recipient's topic
        if (recipientId != null) {
            String destination = "/topic/user." + recipientId;
            System.out.println(" [WebSocket] Sending to: " + destination);
            messagingTemplate.convertAndSend(destination, message);
        }

        // Send to sender's topic (so they see their own message) - only if different
        // from recipient
        if (senderId != null && !senderId.equals(recipientId)) {
            String destination = "/topic/user." + senderId;
            System.out.println(" [WebSocket] Sending to: " + destination);
            messagingTemplate.convertAndSend(destination, message);
        }
    }
}
