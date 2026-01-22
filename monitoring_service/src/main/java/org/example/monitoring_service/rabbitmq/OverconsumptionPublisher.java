package org.example.monitoring_service.rabbitmq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class OverconsumptionPublisher {

    private final RabbitTemplate rabbitTemplate;
    public static final String OVERCONSUMPTION_QUEUE = "overconsumption_queue";

    public OverconsumptionPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishAlert(String deviceId, String deviceName, double actualConsumption, double maxConsumption) {
        Map<String, Object> alert = new HashMap<>();
        alert.put("deviceId", deviceId);
        alert.put("deviceName", deviceName != null ? deviceName : deviceId);
        alert.put("actualConsumption", actualConsumption);
        alert.put("maxConsumption", maxConsumption);
        alert.put("timestamp", LocalDateTime.now().toString());
        alert.put("message", String.format("Device %s exceeded max consumption! Actual: %.2f, Max: %.2f",
                deviceName != null ? deviceName : deviceId, actualConsumption, maxConsumption));

        rabbitTemplate.convertAndSend(OVERCONSUMPTION_QUEUE, alert);

        System.out
                .println("🚨 [OVERCONSUMPTION] Alert sent for device " + (deviceName != null ? deviceName : deviceId) +
                        " (Actual: " + String.format("%.2f", actualConsumption) +
                        ", Max: " + String.format("%.2f", maxConsumption) + ")");
    }
}
