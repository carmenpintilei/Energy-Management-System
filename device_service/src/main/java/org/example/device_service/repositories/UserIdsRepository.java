package org.example.device_service.repositories;

import org.example.device_service.entities.UserIds;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserIdsRepository extends JpaRepository<UserIds, UUID> {
    Optional<UserIds> findByUserId(UUID userId);
}
