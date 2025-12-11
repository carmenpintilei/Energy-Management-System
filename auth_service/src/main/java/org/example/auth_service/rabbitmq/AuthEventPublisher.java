package org.example.auth_service.rabbitmq;

import org.example.auth_service.rabbitmq.events.UserEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuthEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public AuthEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishUserRegisteredEvent(UserEvent event) {
        rabbitTemplate.convertAndSend("sync_exchange", "", event);
        System.out.println(" Sent USER_REGISTERED -> " + event);
    }

    public void publishUserUpdatedEvent(UserEvent event) {
        rabbitTemplate.convertAndSend("sync_exchange", "", event);
        System.out.println(" Sent USER_UPDATED -> " + event);
    }
}
