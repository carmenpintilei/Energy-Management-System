package org.example.user_service.services;

import org.example.user_service.dtos.UserDTO;
import org.example.user_service.dtos.UserUpdateDTO;
import org.example.user_service.entities.User;
import org.example.user_service.repositories.RoleRepository;
import org.example.user_service.repositories.UserRepository;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RestTemplate restTemplate=new RestTemplate();

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository=userRepository;
        this.roleRepository=roleRepository;
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    public Optional<User> getUserById(UUID id){
        return userRepository.findById(id);
    }

    @Transactional
    public UUID createUserInternal(UserDTO req) {
        var role = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalArgumentException("Default role USER not found"));

        var user = new User();
        user.setUsername(req.getUsername());
        user.setRole(role);

        userRepository.save(user);
        return user.getId();
    }

    public String getRoleByUsername(String username) throws Exception {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new Exception("User not found with username: " + username));
        return user.getRole().getName();
    }



//    public void deleteUser(UUID id){
//        userRepository.deleteById(id);
//    }

    public void deleteUser1(UUID id) {

        userRepository.deleteById(id);


        try {
            restTemplate.exchange(
                    "http://reverse-proxy/auth/api/auth/internal/" + id,
                    HttpMethod.DELETE,
                    null,
                    Void.class
            );
        } catch (Exception e) {
            System.err.println("Warning: Failed to delete user from auth-service: " + e.getMessage());
        }
    }
    public void deleteUser(UUID id) {

        userRepository.deleteById(id);


        try {
            restTemplate.exchange(
                    "http://reverse-proxy/auth/api/auth/internal/" + id,
                    HttpMethod.DELETE,
                    null,
                    Void.class
            );
        } catch (Exception e) {
            System.err.println("Warning: Failed to delete user from auth-service: " + e.getMessage());
        }


        try {
            restTemplate.exchange(
                    "http://reverse-proxy/device/api/devices/internal/removeUserFromAll/" + id,
                    HttpMethod.DELETE,
                    null,
                    Void.class
            );
            System.out.println("User " + id + " removed from all devices.");
        } catch (Exception e) {
            System.err.println("Warning: Failed to remove user from devices: " + e.getMessage());
        }
    }



    @Transactional
    public void updateUser(UUID id, UserUpdateDTO dto) {

        var user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setUsername(dto.getUsername());
        var role = roleRepository.findByName(dto.getRole())
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));
        user.setRole(role);
        userRepository.save(user);


        try {
            Map<String, String> body = new HashMap<>();
            body.put("username", dto.getUsername());
            if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
                body.put("password", dto.getPassword());
            }

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body);
            restTemplate.exchange(
                    "http://reverse-proxy/auth/api/auth/internal/update/" + id,
                    HttpMethod.PUT,
                    entity,
                    Void.class
            );
        } catch (Exception e) {
            System.err.println("Failed to update user in auth_service: " + e.getMessage());
        }
    }



}
