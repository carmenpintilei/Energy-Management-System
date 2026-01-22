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
    public void handleUserEvents(org.springframework.amqp.core.Message message) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            byte[] body = message.getBody();

            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> eventMap = mapper.readValue(body, java.util.Map.class);
            String eventType = (String) eventMap.get("eventType");

            // Only process UserEvents, ignore DeviceEvents
            if (eventType != null && (eventType.equals("USER_REGISTERED") || eventType.equals("USER_UPDATED"))) {
                UserEvent event = mapper.readValue(body, UserEvent.class);

                UUID userId = event.getUserId();
                String username = event.getUsername();

                if (userId == null)
                    return;

                if ("USER_REGISTERED".equals(eventType)) {
                    UserIds user = new UserIds();
                    user.setUserId(userId);
                    user.setUsername(username);
                    userIdsRepository.save(user);
                    System.out.println(" [DEVICE] Added new user: " + username);
                } else if ("USER_UPDATED".equals(eventType)) {
                    userIdsRepository.findByUserId(userId).ifPresent(u -> {
                        u.setUsername(username);
                        userIdsRepository.save(u);
                        System.out.println(" [DEVICE] Updated user: " + username);
                    });
                }
            }
            // Silently ignore DeviceEvents
        } catch (Exception e) {
            System.err.println(" [DEVICE] Error processing sync event: " + e.getMessage());
        }
    }
}