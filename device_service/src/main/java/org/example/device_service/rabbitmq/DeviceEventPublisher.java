package org.example.device_service.rabbitmq;

import org.example.device_service.rabbitmq.events.DeviceEvent; // ❗ Import DeviceEvent
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeviceEventPublisher {
    private final RabbitTemplate rabbitTemplate;

    public DeviceEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishDeviceAssigned(String deviceId, String userId) {
        DeviceEvent event = new DeviceEvent("DEVICE_ASSIGNED", deviceId, userId);

        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "", event);
        System.out.println(" [DEVICE] DEVICE_ASSIGNED -> " + event);
    }

    public void publishDeviceUnassigned(String deviceId, String userId) {
        DeviceEvent event = new DeviceEvent("DEVICE_UNASSIGNED", deviceId, userId);

        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "", event);
        System.out.println(" [DEVICE] DEVICE_UNASSIGNED -> " + event);
    }
}