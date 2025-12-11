package org.example.monitoring_service.repositories;

import org.example.monitoring_service.entities.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {}