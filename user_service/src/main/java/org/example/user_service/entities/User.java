package org.example.user_service.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User implements Serializable {

    @Id
    @Column(name = "id")
    // ❗ Schimbare CRITICĂ: Șterge @GeneratedValue și @UuidGenerator
    // ID-ul este acum considerat furnizat de aplicație (sau de evenimentul din auth_service)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String username;
}