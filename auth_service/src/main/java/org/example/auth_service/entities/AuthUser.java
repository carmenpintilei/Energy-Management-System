package org.example.auth_service.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import java.util.UUID;

@Entity
@Table(name = "auth_user")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class AuthUser {
    @Id @GeneratedValue @UuidGenerator
    private UUID id;

    @Column(nullable=false, unique=true)
    private String username;

    @Column(nullable=false)
    private String password;

    @Column(name = "user_id", nullable = false)
    private UUID userId;
}

