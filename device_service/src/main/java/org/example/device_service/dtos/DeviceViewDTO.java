package org.example.device_service.dtos;

import lombok.*;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceViewDTO {
    private UUID id;
    private String name;
    private String description;
    private double maxConsumption;
    private List<String> assignedUsernames;
}
