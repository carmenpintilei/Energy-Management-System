package org.example.monitoring_service.rabbitmq.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceEvent implements Serializable {
    private String eventType; // DEVICE_CREATED, DEVICE_UPDATED, DEVICE_DELETED
    private UUID deviceId;
    private String name;
    private Double maxConsumption;
}