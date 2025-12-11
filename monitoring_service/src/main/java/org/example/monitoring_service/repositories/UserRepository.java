package org.example.monitoring_service.repositories;

import org.example.monitoring_service.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {}