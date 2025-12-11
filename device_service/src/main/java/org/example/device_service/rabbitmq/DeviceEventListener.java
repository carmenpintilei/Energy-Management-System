package org.example.device_service.rabbitmq;

import org.example.device_service.entities.UserIds;
import org.example.device_service.rabbitmq.events.UserEvent;
import org.example.device_service.repositories.UserIdsRepository;
import org.example.device_service.rabbitmq.events.DeviceEvent; // ❗ Import UserEvent
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DeviceEventListener {

    private final UserIdsRepository userIdsRepository;

    public DeviceEventListener(UserIdsRepository userIdsRepository) {
        this.userIdsRepository = userIdsRepository;
    }

    @RabbitListener(queues = "sync_device_queue")
    public void handleUserEvents(UserEvent event) {

        String eventType = event.getEventType();
        UUID userId = event.getUserId();
        String username = event.getUsername();

        if (eventType == null || userId == null) return;

        if ("USER_REGISTERED".equals(eventType)) {
            UserIds user = new UserIds();
            user.setUserId(userId);
            user.setUsername(username);
            userIdsRepository.save(user);
            System.out.println(" [DEVICE] Added new user: " + username);
        }
        else if ("USER_UPDATED".equals(eventType)) {
            userIdsRepository.findByUserId(userId).ifPresent(u -> {
                u.setUsername(username);
                userIdsRepository.save(u);
                System.out.println(" [DEVICE] Updated user: " + username);
            });
        }
    }
}