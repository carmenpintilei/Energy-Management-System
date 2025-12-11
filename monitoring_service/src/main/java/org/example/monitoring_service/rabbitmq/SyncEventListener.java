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
    @RabbitListener(queues = RabbitMQSyncConfig.MONITORING_QUEUE)
    public void handleSyncEvent(Object eventPayload) {

        if (eventPayload instanceof UserEvent userEvent) {
            processUserEvent(userEvent);
        } else if (eventPayload instanceof DeviceEvent deviceEvent) {
            processDeviceEvent(deviceEvent);
        } else {
            System.out.println(" [SYNC] Eveniment de sincronizare necunoscut: " + eventPayload.getClass().getName());
        }
    }

    private void processUserEvent(UserEvent event) {
        String eventType = event.getEventType();
        UUID userId = event.getUserId();

        if (userId == null) return;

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

        if (deviceId == null) return;

        if ("DEVICE_DELETED".equals(eventType)) {
            deviceRepository.deleteById(deviceId);
            System.out.println("🗑 [SYNC] Device " + deviceId + " sters din baza locala.");

        } else if ("DEVICE_CREATED".equals(eventType) || "DEVICE_UPDATED".equals(eventType)) {
            Device device = deviceRepository.findById(deviceId).orElse(new Device());
            device.setDeviceId(deviceId);
            // device.setName(event.getName());
            deviceRepository.save(device);
            System.out.println(" [SYNC] Device " + deviceId + " sincronizat (ADDED/UPDATED).");
        }
    }
}