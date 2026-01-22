package org.example.data_simulator.services;

import org.example.data_simulator.config.RabbitConfig;
import org.example.data_simulator.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import com.fasterxml.jackson.databind.ObjectMapper;


@Service
public class SensorReadingProducer {


    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${simulator.device.ids}")
    private String[] deviceIds;

    private final double BASE_LOAD = 5.0;

    public SensorReadingProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedRate = 10000)
    public void sendRandomData() {
        // Generate data for each device
        for (String deviceId : deviceIds) {
            try {
                Map<String, Object> data = new HashMap<>();

                data.put("sensorId", deviceId);
                data.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

                double currentHour = LocalDateTime.now().getHour();
                double fluctuation = random.nextDouble() * 5.0;
                double measurement = BASE_LOAD + fluctuation;

                if (currentHour >= 18 && currentHour <= 22) {
                    measurement += 10.0 + random.nextDouble() * 5;
                }
                if (currentHour >= 1 && currentHour <= 6) {
                    measurement -= 4.0;
                }

                data.put("measurement", Math.max(0.0, measurement));

                rabbitTemplate.convertAndSend(RabbitConfig.QUEUE_NAME, data);

                System.out.println("[SIMULATOR] Sent message for " + deviceId +
                        " | " + data.get("timestamp") +
                        " | Consum: " + String.format("%.2f", data.get("measurement")));

            } catch (Exception e) {
                System.err.println("[SIMULATOR] Error sending message for " + deviceId + ": " + e.getMessage());
            }
        }
    }
}