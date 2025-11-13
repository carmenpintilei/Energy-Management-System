package org.example.device_service.services;

import org.example.device_service.dtos.DeviceDTO;
import org.example.device_service.dtos.DeviceViewDTO;
import org.example.device_service.entities.Device;
import org.example.device_service.repositories.DeviceRepository;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    private final DeviceRepository repo;
    private final RestTemplate restTemplate=new RestTemplate();

    public DeviceService(DeviceRepository repo) {
        this.repo = repo;
    }


    public List<Device> getAllDevices1() {
        return repo.findAll();
    }

    public List<DeviceViewDTO> getAllDevices2() {
        List<Device> devices = repo.findAll();

        return devices.stream().map(device -> {
            List<String> usernames = new ArrayList<>();

            for (UUID userId : device.getUserIds()) {
                try {
                    // apel prin reverse proxy catre user-service
                    String username = restTemplate.exchange(
                            "http://reverse-proxy/user/api/users/getUsernameById/" + userId,
                            HttpMethod.GET,
                            null,
                            String.class
                    ).getBody();

                    usernames.add(username);
                } catch (Exception e) {
                    usernames.add("(user indisponibil)");
                    System.err.println("Eroare la obtinerea userului pentru device " + device.getId() + ": " + e.getMessage());
                }
            }

            return new DeviceViewDTO(
                    device.getId(),
                    device.getName(),
                    device.getDescription(),
                    device.getMaxConsumption(),
                    usernames
            );
        }).collect(Collectors.toList());
    }

    public List<DeviceViewDTO> getAllDevices() {
        List<Device> devices = repo.findAll();

        return devices.stream().map(device -> {
            List<String> usernames = new ArrayList<>();

            for (UUID userId : device.getUserIds()) {
                try {
                    String url = "http://reverse-proxy/user/api/users/getUsernameById/" + userId;
                    ResponseEntity<String> response = restTemplate.exchange(
                            url,
                            HttpMethod.GET,
                            new HttpEntity<>(new HttpHeaders()), // fără token
                            String.class
                    );

                    if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                        usernames.add(response.getBody());
                    }
                } catch (Exception e) {
                    ///usernames.add("(user indisponibil)");
                    System.err.println("Eroare la userId=" + userId + ": " + e.getMessage());
                }
            }

            return new DeviceViewDTO(
                    device.getId(),
                    device.getName(),
                    device.getDescription(),
                    device.getMaxConsumption(),
                    usernames
            );
        }).toList();
    }

    public Optional<Device> getDeviceById(UUID id) {
        return repo.findById(id);
    }

    public Device createDevice(DeviceDTO dto) {
        Device d = new Device();
        d.setName(dto.getName());
        d.setDescription(dto.getDescription());
        d.setMaxConsumption(dto.getMaxConsumption());
        d.setUserIds(new HashSet<>()); // gol la inceput
        return repo.save(d);
    }

    public Device updateDevice(UUID id, DeviceDTO dto) {
        return repo.findById(id)
                .map(existing -> {
                    existing.setName(dto.getName());
                    existing.setDescription(dto.getDescription());
                    existing.setMaxConsumption(dto.getMaxConsumption());
                    return repo.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Device not found"));
    }

    public void deleteDevice(UUID id) {
        repo.deleteById(id);
    }


    public Device assignDeviceToUser(UUID deviceId, UUID userId) {
        Device device = repo.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("Device not found"));

        Set<UUID> users = device.getUserIds();
        if (users == null) users = new HashSet<>();

        users.add(userId);
        device.setUserIds(users);
        return repo.save(device);
    }


    public Device unassignDeviceFromUser(UUID deviceId, UUID userId) {
        Device device = repo.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("Device not found"));

        Set<UUID> users = device.getUserIds();
        if (users != null) users.remove(userId);

        device.setUserIds(users);
        return repo.save(device);
    }

    public List<Device> getDevicesByUserId(UUID userId) {
        return repo.findAll()
                .stream()
                .filter(d -> d.getUserIds() != null && d.getUserIds().contains(userId))
                .toList();
    }

    @Transactional
    public void removeUserFromAllDevices(UUID userId) {
        List<Device> all = repo.findAll();

        for (Device device : all) {
            if (device.getUserIds().contains(userId)) {
                device.getUserIds().remove(userId);
                repo.save(device);
                System.out.println("Removed user " + userId + " from device " + device.getName());
            }
        }
    }


}
