package org.example.auth_service.services;

import org.example.auth_service.dtos.*;
import org.example.auth_service.entities.AuthUser;
import org.example.auth_service.entities.Role; // ❗ IMPORT NOU
import org.example.auth_service.rabbitmq.AuthEventPublisher;
import org.example.auth_service.rabbitmq.events.UserEvent;
import org.example.auth_service.repositories.AuthUserRepository;
import org.example.auth_service.repositories.RoleRepository; // ❗ IMPORT NOU
import org.example.auth_service.security.JwtService;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


@RestController
@Service
public class AuthService {
    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final RoleRepository roleRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final AuthEventPublisher eventPublisher;

    public AuthService(AuthUserRepository r, PasswordEncoder e, JwtService j, AuthEventPublisher eventPublisher, RoleRepository roleRepository){
        this.authUserRepository=r;
        this.encoder=e;
        this.jwt=j;
        this.eventPublisher = eventPublisher;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public void register(RegisterDTO req) {
        if (authUserRepository.findByUsername(req.getUsername()).isPresent())
            throw new IllegalArgumentException("username already in use");

        Role defaultRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException("Rolul implicit 'USER' nu a fost găsit. Asigură-te că tabela de roluri conține 'USER'."));


        UUID newUserId = UUID.randomUUID();

        AuthUser authUser = new AuthUser();
        authUser.setUsername(req.getUsername());
        authUser.setPassword(encoder.encode(req.getPassword()));

        authUser.setUserId(newUserId);

        authUser.setRole(defaultRole);

        AuthUser saved = authUserRepository.save(authUser);

        UserEvent event = new UserEvent("USER_REGISTERED", saved.getUserId(), saved.getUsername());
        eventPublisher.publishUserRegisteredEvent(event);
    }


    public String login(LoginDTO req) {
        AuthUser user = authUserRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!encoder.matches(req.getPassword(), user.getPassword()))
            throw new IllegalArgumentException("Invalid username or password");

        return jwt.generateToken(
                user.getUsername(),
                user.getRole().getName(), // extrage rolul real
                user.getUserId()
        );
    }

    @Transactional
    public void deleteByUserId(UUID userId) {
        authUserRepository.findByUserId(userId)
                .ifPresent(authUserRepository::delete);
    }

    @Transactional
    public void updateUserByUserIdSimplu(UUID userId, String newUsername) {
        authUserRepository.findByUserId(userId).ifPresent(authUser -> {
            authUser.setUsername(newUsername);
            authUserRepository.save(authUser);
        });
    }



    @Transactional
    public void updateUserByUserId(UUID userId, String newUsername, String newPassword) {
        authUserRepository.findByUserId(userId).ifPresent(authUser -> {
            if (newUsername != null && !newUsername.isBlank()) {
                authUser.setUsername(newUsername);
            }
            if (newPassword != null && !newPassword.isBlank()) {
                authUser.setPassword(encoder.encode(newPassword));
            }
            AuthUser saved = authUserRepository.save(authUser);

            UserEvent event = new UserEvent("USER_UPDATED", userId, saved.getUsername());
            eventPublisher.publishUserUpdatedEvent(event);
            System.out.println(" USER_UPDATED event trimis pentru " + userId);
        });
    }
}