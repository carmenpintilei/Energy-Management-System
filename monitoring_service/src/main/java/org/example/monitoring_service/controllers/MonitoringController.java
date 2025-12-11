package org.example.monitoring_service.controllers;

import org.example.monitoring_service.entities.HourlyConsumption;
import org.example.monitoring_service.repositories.HourlyConsumptionRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {

    private final HourlyConsumptionRepository hourlyConsumptionRepository;

    public MonitoringController(HourlyConsumptionRepository hourlyConsumptionRepository) {
        this.hourlyConsumptionRepository = hourlyConsumptionRepository;
    }


    @GetMapping("/{deviceId}")
    public ResponseEntity<List<HourlyConsumption>> getHourlyConsumption(
            @PathVariable String deviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);

        List<HourlyConsumption> consumptionData = hourlyConsumptionRepository
                .findByDeviceIdAndTimestampBetweenOrderByTimestampAsc(deviceId, startOfDay, endOfDay);

        if (consumptionData.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(consumptionData);
    }
}