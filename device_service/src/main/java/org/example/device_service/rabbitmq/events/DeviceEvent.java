package org.example.device_service.rabbitmq.events; // Ajustează pachetul

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor // Crucial pentru Jackson
public class DeviceEvent {
    private String eventType; // DEVICE_ASSIGNED, DEVICE_UNASSIGNED
    private String deviceId;
    private String userId;
}