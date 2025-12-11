package org.example.user_service.rabbitmq;

import org.example.user_service.entities.User;
import org.example.user_service.repositories.UserRepository;
import org.example.user_service.rabbitmq.events.UserEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional; // ❗ IMPORT NOU

import java.util.UUID;

@Component
public class UserEventListener {

    private final UserRepository userRepository;

    public UserEventListener(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    @RabbitListener(queues = "sync_user_queue")
    public void handleUserEvents(UserEvent event) {

        String eventType = event.getEventType();
        UUID userId = event.getUserId();
        String username = event.getUsername();

        if (userId == null) {
            System.err.println(" [USER] Eveniment primit fără ID valid.");
            return;
        }

        switch (eventType) {
            case "USER_REGISTERED" -> {
                User user = new User();
                user.setId(userId);
                user.setUsername(username);
                userRepository.save(user);
                System.out.println(" [USER] User registered and synchronized: " + username);
            }
            case "USER_UPDATED" -> {
                userRepository.findById(userId).ifPresent(u -> {
                    u.setUsername(username);
                    userRepository.save(u);
                    System.out.println(" [USER] Updated username for " + userId + " -> " + username);
                });
            }
            default -> System.out.println(" [USER] Eveniment necunoscut: " + eventType);
        }
    }
}