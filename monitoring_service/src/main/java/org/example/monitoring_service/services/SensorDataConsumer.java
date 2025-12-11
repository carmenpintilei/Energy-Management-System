package org.example.monitoring_service.services;

import org.example.monitoring_service.entities.HourlyConsumption;
import org.example.monitoring_service.repositories.HourlyConsumptionRepository;
import org.example.monitoring_service.rabbitmq.RabbitMQDataConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class SensorDataConsumer {

    private final HourlyConsumptionRepository hourlyRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public SensorDataConsumer(HourlyConsumptionRepository hourlyRepository) {
        this.hourlyRepository = hourlyRepository;
    }

    @RabbitListener(queues = RabbitMQDataConfig.DATA_QUEUE_NAME)
    public void receiveMessageAndAggregate(String jsonMessage) {
        try {
            Map<String, Object> message = objectMapper.readValue(jsonMessage, Map.class);

            String timestampStr = (String) message.get("timestamp");
            double measurement = Double.parseDouble(message.get("measurement").toString());
            String deviceId = (String) message.get("sensorId");

            LocalDateTime measurementTime = LocalDateTime.parse(timestampStr, FORMATTER);

            LocalDateTime hourlyInterval = measurementTime
                    .withMinute(0)
                    .withSecond(0)
                    .plusHours(1);

            HourlyConsumption hc = hourlyRepository
                    .findByDeviceIdAndTimestamp(deviceId, hourlyInterval)
                    .orElseGet(() -> {
                        HourlyConsumption newHc = new HourlyConsumption();
                        newHc.setDeviceId(deviceId);
                        newHc.setTimestamp(hourlyInterval);
                        newHc.setEnergyConsumption(0.0);
                        return newHc;
                    });

            hc.setEnergyConsumption(hc.getEnergyConsumption() + measurement);
            hourlyRepository.save(hc);

            System.out.println("[MONITORING] Agregat pentru " + deviceId +
                    " la " + hourlyInterval.format(DateTimeFormatter.ISO_LOCAL_TIME) +
                    ". Consum total: " + String.format("%.2f", hc.getEnergyConsumption()));

        } catch (Exception e) {
            System.err.println("Eroare la procesarea mesajului de monitoring: " + e.getMessage());
        }
    }
}