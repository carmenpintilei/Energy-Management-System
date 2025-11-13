package org.example.auth_service.controllers;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import org.example.auth_service.dtos.*;
import org.example.auth_service.services.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService=authService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterDTO req) {
        authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginDTO req){
        String token = authService.login(req);
        return ResponseEntity.ok(Map.of("token", token));
    }

    @Hidden
    @DeleteMapping("/internal/{userId}")
    public ResponseEntity<Void> deleteByUserId(@PathVariable UUID userId) {
        authService.deleteByUserId(userId);
        return ResponseEntity.noContent().build();
    }

    @Hidden
    @PutMapping("/internal/update/{userId}")
    public ResponseEntity<Void> updateUserInternal(@PathVariable UUID userId, @RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        authService.updateUserByUserId(userId, username,password);
        return ResponseEntity.noContent().build();
    }


}
