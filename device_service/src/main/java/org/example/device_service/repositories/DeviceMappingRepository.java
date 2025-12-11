package org.example.device_service.repositories;

import org.example.device_service.entities.DeviceMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeviceMappingRepository extends JpaRepository<DeviceMapping, UUID> {
    List<DeviceMapping> findByUser_UserId(UUID userId);
}
