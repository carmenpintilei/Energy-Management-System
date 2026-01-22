package org.example.chat_service.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.chat_service.entities.Chat;
import org.example.chat_service.services.ChatService;

import java.util.List;

@RestController
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/history/{userId1}/{userId2}")
    public ResponseEntity<List<Chat>> getChatHistory(
            @PathVariable String userId1,
            @PathVariable String userId2) {
        List<Chat> history = chatService.getChatHistory(userId1, userId2);
        return ResponseEntity.ok(history);
    }
}

