package org.example.monitoring_service.services;

import org.example.monitoring_service.entities.Device;
import org.example.monitoring_service.entities.HourlyConsumption;
import org.example.monitoring_service.rabbitmq.OverconsumptionPublisher;
import org.example.monitoring_service.repositories.DeviceRepository;
import org.example.monitoring_service.repositories.HourlyConsumptionRepository;
import org.example.monitoring_service.rabbitmq.RabbitMQDataConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

@Service
public class SensorDataConsumer {

    private final HourlyConsumptionRepository hourlyRepository;
    private final DeviceRepository deviceRepository;
    private final OverconsumptionPublisher overconsumptionPublisher;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public SensorDataConsumer(HourlyConsumptionRepository hourlyRepository,
            DeviceRepository deviceRepository,
            OverconsumptionPublisher overconsumptionPublisher) {
        this.hourlyRepository = hourlyRepository;
        this.deviceRepository = deviceRepository;
        this.overconsumptionPublisher = overconsumptionPublisher;
    }

    @RabbitListener(queues = "#{@sensorDataQueue.name}")
    public void receiveMessageAndAggregate(Map<String, Object> message) {
        try {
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

            // Check for overconsumption
            checkOverconsumption(deviceId, hc.getEnergyConsumption());

        } catch (Exception e) {
            System.err.println("Eroare la procesarea mesajului de monitoring: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void checkOverconsumption(String deviceId, double currentConsumption) {
        try {
            UUID deviceUUID = UUID.fromString(deviceId);
            Device device = deviceRepository.findById(deviceUUID).orElse(null);

            if (device != null && device.getMaxConsumption() != null) {
                if (currentConsumption > device.getMaxConsumption()) {
                    overconsumptionPublisher.publishAlert(deviceId, device.getName(), currentConsumption,
                            device.getMaxConsumption());
                }
            }
        } catch (Exception e) {
            // Device ID might not be a UUID (e.g., "device-1", "device-2")
            // In this case, skip overconsumption check
            System.out.println("[MONITORING] Skipping overconsumption check for non-UUID device: " + deviceId);
        }
    }
}
