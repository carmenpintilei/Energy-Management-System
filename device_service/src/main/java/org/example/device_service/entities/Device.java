package org.example.device_service.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "devices")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Device {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double maxConsumption;

    private String description;

    @ElementCollection
    @CollectionTable(name = "device_users", joinColumns = @JoinColumn(name = "device_id"))
    @Column(name = "user_id")
    private Set<UUID> userIds = new HashSet<>();
}

