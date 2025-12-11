package org.example.device_service.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;
import java.util.Set;

@Entity
@Table(name = "user_ids")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserIds implements Serializable {

    private static final long serialVersionUID = 1L;


    @Id
    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "username", nullable = false)
    private String username;

    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<DeviceMapping> deviceMappings;
}