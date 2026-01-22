package org.example.monitoring_service.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "device_ids")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Device {

    @Id
    private UUID deviceId;

    private String name;

    private Double maxConsumption;

}