package org.example.auth_service.services;

import org.example.auth_service.dtos.*;
import org.example.auth_service.entities.AuthUser;
import org.example.auth_service.repositories.AuthUserRepository;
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
    private final RestTemplate restTemplate = new RestTemplate();

    public AuthService(AuthUserRepository r, PasswordEncoder e, JwtService j){
        this.authUserRepository=r;
        this.encoder=e;
        this.jwt=j;
    }

    @Transactional
    public void register(RegisterDTO req) {
        if (authUserRepository.findByUsername(req.getUsername()).isPresent())
            throw new IllegalArgumentException("username already in use");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of(
                "username", req.getUsername()
        );

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        UUID userId = restTemplate.postForObject(
                "http://reverse-proxy/user/api/users/internal",
                entity,
                UUID.class
        );

        AuthUser authUser = new AuthUser();
        authUser.setUsername(req.getUsername());
        authUser.setPassword(encoder.encode(req.getPassword()));
        authUser.setUserId(userId);
        authUserRepository.save(authUser);
    }

    public String login(LoginDTO req) {
        Optional<AuthUser> optional = authUserRepository.findByUsername(req.getUsername());
        if (optional.isEmpty() || !encoder.matches(req.getPassword(), optional.get().getPassword()))
            throw new IllegalArgumentException("Invalid username or password");

        HttpHeaders headers = new HttpHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                "http://reverse-proxy/user/api/users/internal/role/" + req.getUsername(),
                HttpMethod.GET,
                entity,
                String.class
        );

        String role = response.getBody();

        return jwt.generateToken(req.getUsername(), role, UUID.fromString(optional.get().getUserId().toString()));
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
            authUserRepository.save(authUser);
        });
    }



}
