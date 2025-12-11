package org.example.monitoring_service.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "hourly_consumption")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter

public class HourlyConsumption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String deviceId;


    private LocalDateTime timestamp;


    private double energyConsumption;


}