package org.example.user_service.controllers;

import io.swagger.v3.oas.annotations.Hidden;
import org.example.user_service.dtos.UserDTO;
import org.example.user_service.dtos.UserResponseDTO;
import org.example.user_service.dtos.UserUpdateDTO;
import org.example.user_service.entities.User;
import org.example.user_service.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin("*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ==========================
    // GET ALL USERS
    // ==========================
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAllUsers")
    public ResponseEntity<?> getAllUsers() {
        List<UserResponseDTO> users = userService.getAllUsers().stream()
                .map(u -> new UserResponseDTO(u.getId(), u.getUsername(), null)) // rolul e acum în auth_service
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // ==========================
    // GET USER BY ID
    // ==========================
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getUser/{id}")
    public ResponseEntity<?> getUserById(@PathVariable UUID id) {
        Optional<User> opt = userService.getUserById(id);
        return opt.map(u -> ResponseEntity.ok(
                        new UserResponseDTO(u.getId(), u.getUsername(), null)))
                .orElse(ResponseEntity.notFound().build());
    }

    // ==========================
    // CREATE USER INTERNAL (folosit de auth_service)
    // ==========================
    @Hidden
    @PostMapping("/internal")
    public ResponseEntity<UUID> createUserInternal(@RequestBody UserDTO req) {
        UUID id = userService.createUserInternal(req);
        return ResponseEntity.ok(id);
    }

    // ==========================
    // GET ROLE (deprecated – rolurile sunt în auth_service)
    // ==========================
    @Hidden
    @GetMapping("/internal/role/{username}")
    public ResponseEntity<String> getRoleByUsername(@PathVariable String username) {
        return ResponseEntity.ok("Role management moved to auth_service");
    }

    // ==========================
    // DELETE USER
    // ==========================
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteUser/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================
    // UPDATE USER
    // ==========================
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/updateUser/{id}")
    public ResponseEntity<?> updateUser(@PathVariable UUID id, @RequestBody UserUpdateDTO req) {
        try {
            userService.updateUser(id, req);
            return ResponseEntity.ok("User updated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    // ==========================
    // GET USERNAME BY ID (folosit de device_service)
    // ==========================
    @GetMapping("/getUsernameById/{id}")
    public ResponseEntity<String> getUsernameById(@PathVariable UUID id) {
        return userService.getUserById(id)
                .map(user -> ResponseEntity.ok(user.getUsername()))
                .orElse(ResponseEntity.notFound().build());
    }
}
