package org.example.monitoring_service.rabbitmq.events;

import java.io.Serializable;
import java.util.UUID;

public class DeviceEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private UUID deviceId;
    private String name;
    private Double maxConsumption;
    private String eventType; // Ex: "DEVICE_CREATED", "DEVICE_UPDATED", "DEVICE_DELETED"

    public DeviceEvent() {}

    // Asigurați-vă că includeți Getters & Setters pentru toate câmpurile
    public UUID getDeviceId() { return deviceId; }
    public void setDeviceId(UUID deviceId) { this.deviceId = deviceId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getMaxConsumption() { return maxConsumption; }
    public void setMaxConsumption(Double maxConsumption) { this.maxConsumption = maxConsumption; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    @Override
    public String toString() {
        return "DeviceEvent{" +
                "deviceId=" + deviceId +
                ", eventType='" + eventType + '\'' +
                '}';
    }
}