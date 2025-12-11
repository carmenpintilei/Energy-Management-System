package org.example.auth_service.config;

import jakarta.annotation.PostConstruct;
import org.example.auth_service.entities.Role;
import org.example.auth_service.repositories.RoleRepository;
import org.springframework.stereotype.Component;

@Component
public class RoleSeeder {
    private final RoleRepository repo;

    public RoleSeeder(RoleRepository repo) {
        this.repo = repo;
    }

    @PostConstruct
    public void seed() {
        if (repo.findByName("ADMIN").isEmpty()) {
            Role admin = new Role();
            admin.setName("ADMIN");
            repo.save(admin);
        }
        if (repo.findByName("USER").isEmpty()) {
            Role user = new Role();
            user.setName("USER");
            repo.save(user);
        }
        System.out.println("Roles seeded successfully");
    }
}

