package org.example.monitoring_service.rabbitmq;

import org.example.monitoring_service.entities.Device;
import org.example.monitoring_service.entities.User;
import org.example.monitoring_service.repositories.DeviceRepository;
import org.example.monitoring_service.repositories.UserRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// NOTA: Asigurati-va ca aceste clase de evenimente (UserEvent, DeviceEvent)
// sunt disponibile in classpath-ul Monitoring Microservice!
import org.example.monitoring_service.rabbitmq.events.UserEvent;
import org.example.monitoring_service.rabbitmq.events.DeviceEvent;
import java.util.UUID;

@Component
public class SyncEventListener {

    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;

    public SyncEventListener(UserRepository userRepository, DeviceRepository deviceRepository) {
        this.userRepository = userRepository;
        this.deviceRepository = deviceRepository;
    }

    @Transactional
    @RabbitListener(queues = RabbitMQSyncConfig.MONITORING_QUEUE, containerFactory = "syncListenerContainerFactory")
    public void handleSyncEvent(org.springframework.amqp.core.Message message) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            byte[] body = message.getBody();
            String jsonString = new String(body);

            System.out.println(" [SYNC] Received message: " + jsonString);

            // Parse as generic map to check eventType field
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> eventMap = mapper.readValue(body, java.util.Map.class);
            String eventType = (String) eventMap.get("eventType");

            System.out.println(" [SYNC] Event type: " + eventType);

            // Determine type based on eventType field
            if (eventType != null && (eventType.equals("USER_REGISTERED") ||
                    eventType.equals("USER_UPDATED") || eventType.equals("USER_DELETED"))) {
                UserEvent userEvent = mapper.readValue(body, UserEvent.class);
                processUserEvent(userEvent);
            } else if (eventType != null && (eventType.equals("DEVICE_CREATED") ||
                    eventType.equals("DEVICE_UPDATED") || eventType.equals("DEVICE_DELETED"))) {
                DeviceEvent deviceEvent = mapper.readValue(body, DeviceEvent.class);
                processDeviceEvent(deviceEvent);
            } else {
                System.out.println(" [SYNC] Unknown event type: " + eventType);
            }
        } catch (Exception e) {
            System.err.println(" [SYNC] Error processing sync event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void processUserEvent(UserEvent event) {
        String eventType = event.getEventType();
        UUID userId = event.getUserId();

        if (userId == null)
            return;

        if ("USER_DELETED".equals(eventType)) {
            userRepository.deleteById(userId);
            System.out.println(" [SYNC] User " + userId + " sters din baza locala.");
        } else if ("USER_REGISTERED".equals(eventType) || "USER_UPDATED".equals(eventType)) {
            User user = userRepository.findById(userId).orElse(new User());
            user.setUserId(userId);
            user.setUsername(event.getUsername());
            userRepository.save(user);
            System.out.println(" [SYNC] User " + userId + " sincronizat (ADDED/UPDATED).");
        }
    }

    private void processDeviceEvent(DeviceEvent event) {
        String eventType = event.getEventType();
        UUID deviceId = event.getDeviceId();

        if (deviceId == null)
            return;

        if ("DEVICE_DELETED".equals(eventType)) {
            deviceRepository.deleteById(deviceId);
            System.out.println("🗑 [SYNC] Device " + deviceId + " sters din baza locala.");

        } else if ("DEVICE_CREATED".equals(eventType) || "DEVICE_UPDATED".equals(eventType)) {
            Device device = deviceRepository.findById(deviceId).orElse(new Device());
            device.setDeviceId(deviceId);
            device.setName(event.getName());
            device.setMaxConsumption(event.getMaxConsumption());
            deviceRepository.save(device);
            System.out.println(" [SYNC] Device " + deviceId + " (" + event.getName()
                    + ") sincronizat (ADDED/UPDATED) with maxConsumption: " + event.getMaxConsumption());
        }
    }
}