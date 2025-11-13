package org.example.device_service.dtos;

import lombok.*;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceDTO {
    private String name;
    private String description;
    private double maxConsumption;
}
