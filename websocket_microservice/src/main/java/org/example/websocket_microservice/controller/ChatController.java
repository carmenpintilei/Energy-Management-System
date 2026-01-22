package org.example.websocket_microservice.controller;

import org.example.websocket_microservice.dtos.ChatDTO;
import org.example.websocket_microservice.rabbitmq.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {
    private final RabbitTemplate rabbitTemplate;

    public ChatController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @MessageMapping("/chat")
    public void processMessage(@Payload ChatDTO chatMessage) {
        System.out.println(
                " [WebSocket] Received message from " + chatMessage.getSenderId() + ": " + chatMessage.getContent());
        rabbitTemplate.convertAndSend(RabbitMQConfig.CHAT_INPUT_QUEUE, chatMessage);
        System.out.println(" [WebSocket] Sent to RabbitMQ chat_input_queue");
    }
}
