package org.example.websocket_microservice.config;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

public class UserHandshakeHandler extends DefaultHandshakeHandler {
    @SuppressWarnings("null")
    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler,
            Map<String, Object> attributes) {
        String query = request.getURI().getQuery();
        String userId = null;

        if (query != null && query.contains("user=")) {
            for (String param : query.split("&")) {
                if (param.startsWith("user=")) {
                    userId = param.substring(5);
                    break;
                }
            }
        }

        if (userId == null) {
            userId = UUID.randomUUID().toString();
        }

        System.out.println(" [Handshake] Setting Principal for user: " + userId);

        final String finalUserId = userId;
        return new Principal() {
            @Override
            public String getName() {
                return finalUserId;
            }
        };
    }
}
