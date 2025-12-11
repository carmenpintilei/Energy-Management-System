package org.example.user_service.rabbitmq;

import org.example.user_service.rabbitmq.events.UserEvent; // ❗ NOU: Importă clasa de eveniment
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public UserEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishUserDeleted(UUID userId) {

        UserEvent event = new UserEvent("USER_DELETED", userId, null);

        rabbitTemplate.convertAndSend("sync_exchange", "", event);
        System.out.println(" [USER] Sent USER_DELETED -> " + userId);
    }

    public void publishUserUpdated(UUID userId, String username) {
        UserEvent event = new UserEvent("USER_UPDATED", userId, username);

        rabbitTemplate.convertAndSend("sync_exchange", "", event);
        System.out.println(" [USER] Sent USER_UPDATED -> " + username);
    }
}