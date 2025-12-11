package org.example.device_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    private List<String> usernames;
}
