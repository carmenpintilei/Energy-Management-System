package org.example.device_service.controllers;

import org.example.device_service.dtos.DeviceDTO;
import org.example.device_service.dtos.DeviceViewDTO;
import org.example.device_service.entities.Device;
import org.example.device_service.services.DeviceService;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import org.example.device_service.security.JwtService;


import java.util.*;

@RestController
@RequestMapping("/api/devices")
@CrossOrigin("*")
public class DeviceController {

    private final DeviceService service;

    private final JwtService jwtService;

    public DeviceController(DeviceService service,JwtService jwtService) {
        this.service = service;
        this.jwtService=jwtService;
    }

    ///A
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAllDevices")
    public List<DeviceViewDTO> getAllDevices() {
        return service.getAllDevices();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getDeviceById/{id}")
    public ResponseEntity<Device> getDeviceById(@PathVariable UUID id) {
        return service.getDeviceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/createDevice")
    public ResponseEntity<Device> createDevice(@RequestBody DeviceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDevice(dto));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/updateDevice/{id}")
    public ResponseEntity<Device> updateDevice(@PathVariable UUID id, @RequestBody DeviceDTO dto) {
        return ResponseEntity.ok(service.updateDevice(id, dto));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteDevice/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        service.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{deviceId}/assign/{userId}")
    public ResponseEntity<Device> assignDeviceToUser(@PathVariable UUID deviceId, @PathVariable UUID userId) {
        return ResponseEntity.ok(service.assignDeviceToUser(deviceId, userId));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{deviceId}/unassign/{userId}")
    public ResponseEntity<Device> unassignDeviceFromUser(@PathVariable UUID deviceId, @PathVariable UUID userId) {
        return ResponseEntity.ok(service.unassignDeviceFromUser(deviceId, userId));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/myDevices")
    public ResponseEntity<List<Device>> getMyDevices(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UUID userId = jwtService.extractUserId(authHeader);
        List<Device> devices = service.getDevicesByUserId(userId);

        return ResponseEntity.ok(devices);
    }

    @DeleteMapping("/internal/removeUserFromAll/{userId}")
    public ResponseEntity<Void> removeUserFromAllDevices(@PathVariable UUID userId) {
        service.removeUserFromAllDevices(userId);
        return ResponseEntity.noContent().build();
    }

}
