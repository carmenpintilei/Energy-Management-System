package org.example.device_service.controllers;

import org.example.device_service.dtos.DeviceDTO;
import org.example.device_service.dtos.DeviceViewDTO;
import org.example.device_service.entities.Device;
import org.example.device_service.entities.DeviceMapping;
import org.example.device_service.services.DeviceService;
import org.example.device_service.security.JwtService;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.*;

@RestController
@RequestMapping("/api/devices")
@CrossOrigin("*")
public class DeviceController {

    private final DeviceService service;
    private final JwtService jwtService;

    public DeviceController(DeviceService service, JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    // 🔹 Vizualizare toate device-urile (ADMIN)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getAllDevices")
    public ResponseEntity<List<DeviceViewDTO>> getAllDevices() {
        return ResponseEntity.ok(service.getAllDevices());
    }

    // 🔹 Vizualizare device după ID
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/getDeviceById/{id}")
    public ResponseEntity<Device> getDeviceById(@PathVariable UUID id) {
        return service.getDeviceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 🔹 Creare device nou
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/createDevice")
    public ResponseEntity<Device> createDevice(@RequestBody DeviceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDevice(dto));
    }

//    // 🔹 Actualizare device existent
//    @PreAuthorize("hasRole('ADMIN')")
//    @PutMapping("/updateDevice/{id}")
//    public ResponseEntity<Device> updateDevice(@PathVariable UUID id, @RequestBody DeviceDTO dto) {
//        return ResponseEntity.ok(service.updateDevice(id, dto));
//    }

    // 🔹 Actualizare device existent
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/updateDevice/{id}")
    public ResponseEntity<Void> updateDevice(@PathVariable UUID id, @RequestBody DeviceDTO dto) {
        service.updateDevice(id, dto);
        // 🔑 CORECȚIE: Returnează 204 No Content pentru a evita erori de serializare
        return ResponseEntity.noContent().build();
    }

    // 🔹 Ștergere device
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/deleteDevice/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        service.deleteDevice(id);
        return ResponseEntity.noContent().build();
    }

    // 🔹 Asignare device la user
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{deviceId}/assign/{userId}")
    public ResponseEntity<DeviceMapping> assignDeviceToUser(@PathVariable UUID deviceId, @PathVariable UUID userId) {
        return ResponseEntity.ok(service.assignDeviceToUser(deviceId, userId));
    }

    // 🔹 Dezalocare device de la user
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{deviceId}/unassign/{userId}")
    public ResponseEntity<Void> unassignDeviceFromUser(@PathVariable UUID deviceId, @PathVariable UUID userId) {
        service.unassignDeviceFromUser(deviceId, userId);
        return ResponseEntity.noContent().build();
    }

    // 🔹 Vizualizare device-uri proprii (USER)
//    ///@PreAuthorize("hasRole('USER')")
//    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
//    @GetMapping("/myDevices")
//    public ResponseEntity<List<Device>> getMyDevices(HttpServletRequest request) {
//        String authHeader = request.getHeader("Authorization");
//        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
//        }
//
//        UUID userId = jwtService.extractUserId(authHeader);
//        List<Device> devices = service.getDevicesByUserId(userId);
//
//        return ResponseEntity.ok(devices);
//    }

    // DeviceController.java

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/myDevices")

    public ResponseEntity<List<DeviceViewDTO>> getMyDevices(@RequestHeader("Authorization") String authHeader) {


        UUID userId = jwtService.extractUserId(authHeader);

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        List<DeviceViewDTO> devices = service.getDevicesByUserId(userId);

        return ResponseEntity.ok(devices);
    }

    @DeleteMapping("/internal/removeUserFromAll/{userId}")
    public ResponseEntity<Void> removeUserFromAllDevices(@PathVariable UUID userId) {
        service.removeUserFromAllDevices(userId);
        return ResponseEntity.noContent().build();
    }
}
