package org.example.monitoring_service.repositories;

import org.example.monitoring_service.entities.HourlyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumption, Long> {



    Optional<HourlyConsumption> findByDeviceIdAndTimestamp(String deviceId, LocalDateTime timestamp);


    List<HourlyConsumption> findByDeviceIdAndTimestampBetweenOrderByTimestampAsc(
            String deviceId, LocalDateTime start, LocalDateTime end);
}