package org.example.device_service.rabbitmq;

import org.example.device_service.rabbitmq.events.DeviceEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DeviceEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    public DeviceEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // CRUD Events for Device Synchronization
    public void publishDeviceCreated(UUID deviceId, String name, Double maxConsumption) {
        DeviceEvent event = new DeviceEvent("DEVICE_CREATED", deviceId, name, maxConsumption);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "", event);
        System.out.println(" [DEVICE] DEVICE_CREATED -> " + deviceId + " (maxConsumption: " + maxConsumption + ")");
    }

    public void publishDeviceUpdated(UUID deviceId, String name, Double maxConsumption) {
        DeviceEvent event = new DeviceEvent("DEVICE_UPDATED", deviceId, name, maxConsumption);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "", event);
        System.out.println(" [DEVICE] DEVICE_UPDATED -> " + deviceId + " (maxConsumption: " + maxConsumption + ")");
    }

    public void publishDeviceDeleted(UUID deviceId) {
        DeviceEvent event = new DeviceEvent("DEVICE_DELETED", deviceId, null, null);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "", event);
        System.out.println(" [DEVICE] DEVICE_DELETED -> " + deviceId);
    }
}
