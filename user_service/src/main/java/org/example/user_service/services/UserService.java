package org.example.user_service.services;

import org.example.user_service.dtos.UserDTO;
import org.example.user_service.dtos.UserUpdateDTO;
import org.example.user_service.entities.User;
import org.example.user_service.repositories.UserRepository;
import org.example.user_service.rabbitmq.UserEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final UserEventPublisher eventPublisher;

    public UserService(UserRepository userRepository,
                       UserEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    // ==========================
    // CRUD OPERATIONS
    // ==========================

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(UUID id) {
        return userRepository.findById(id);
    }
//
//    @Transactional
//    public UUID createUserInternal1(UserDTO req) {
//        var role = roleRepository.findByName("USER")
//                .orElseThrow(() -> new IllegalArgumentException("Default role USER not found"));
//
//        var user = new User();
//        user.setUsername(req.getUsername());
//        ///user.setRole(role);
//
//        userRepository.save(user);
//
//        System.out.println("✅ [USER] Created new user: " + user.getUsername());
//        return user.getId();
//    }

    @Transactional
    public UUID createUserInternal(UserDTO req) {
        // 🔹 Creăm doar userul fără rol, pentru că rolurile sunt în auth_service
        var user = new User();
        user.setUsername(req.getUsername());
        userRepository.save(user);

        System.out.println("✅ [USER] Created new user: " + user.getUsername());
        return user.getId();
    }


//    public String getRoleByUsername(String username) throws Exception {
//        User user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new Exception("User not found with username: " + username));
//        return user.getRole().getName();
//    }

    // ==========================
    // DELETE USER
    // ==========================

    @Transactional
    public void deleteUser(UUID id) {
        userRepository.deleteById(id);

        // 🔹 Trimitem eveniment RabbitMQ către auth_service și device_service
        eventPublisher.publishUserDeleted(id);

        System.out.println("🗑️ [USER] Deleted user " + id + " și trimis eveniment USER_DELETED");
    }

    // ==========================
    // UPDATE USER
    // ==========================

//    @Transactional
//    public void updateUser1(UUID id, UserUpdateDTO dto) {
//        var user = userRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        user.setUsername(dto.getUsername());
//
//        var role = roleRepository.findByName(dto.getRole())
//                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
//
//        ///user.setRole(role);
//        userRepository.save(user);
//
//        // 🔹 Trimitem eveniment RabbitMQ către auth_service
//        eventPublisher.publishUserUpdated(id, dto.getUsername());
//
//        System.out.println("✏️ [USER] Updated user " + dto.getUsername() + " și trimis eveniment USER_UPDATED");
//    }
    @Transactional
    public void updateUser(UUID id, UserUpdateDTO dto) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Actualizez doar username-ul
        user.setUsername(dto.getUsername());
        userRepository.save(user);

        // 🔹 Trimit eveniment RabbitMQ către auth_service
        eventPublisher.publishUserUpdated(id, dto.getUsername());

        System.out.println("✏️ [USER] Updated user " + dto.getUsername() + " și trimis eveniment USER_UPDATED");
    }

}
