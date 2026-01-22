package org.example.device_service.services;

import org.example.device_service.dtos.DeviceDTO;
import org.example.device_service.dtos.DeviceViewDTO;
import org.example.device_service.entities.Device;
import org.example.device_service.entities.DeviceMapping;
import org.example.device_service.entities.UserIds;
import org.example.device_service.rabbitmq.DeviceEventPublisher;
import org.example.device_service.repositories.DeviceMappingRepository;
import org.example.device_service.repositories.DeviceRepository;
import org.example.device_service.repositories.UserIdsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final UserIdsRepository userIdsRepository;
    private final DeviceMappingRepository mappingRepository;
    private final DeviceEventPublisher eventPublisher;

    public DeviceService(DeviceRepository deviceRepository,
            UserIdsRepository userIdsRepository,
            DeviceMappingRepository mappingRepository,
            DeviceEventPublisher eventPublisher) {
        this.deviceRepository = deviceRepository;
        this.userIdsRepository = userIdsRepository;
        this.mappingRepository = mappingRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<DeviceViewDTO> getAllDevices() {
        List<Device> devices = deviceRepository.findAll();

        List<DeviceMapping> allMappings = mappingRepository.findAll();

        Map<UUID, String> userIdToUsernameMap = userIdsRepository.findAll().stream()
                .collect(Collectors.toMap(UserIds::getUserId, UserIds::getUsername, (u1, u2) -> u1));

        return devices.stream().map(device -> {

            List<UUID> assignedUserIds = allMappings.stream()
                    .filter(m -> m.getDevice().getId().equals(device.getId()))
                    .map(m -> m.getUser().getUserId()) // Preluăm ID-ul sincronizat
                    .toList();

            List<String> usernames = assignedUserIds.stream()
                    .map(userIdToUsernameMap::get) // Caută numele în mapă
                    .filter(Objects::nonNull)
                    .toList();

            return new DeviceViewDTO(
                    device.getId(),
                    device.getName(),
                    device.getDescription(),
                    device.getMaxConsumption(),
                    usernames);
        }).toList();
    }

    public Optional<Device> getDeviceById(UUID id) {
        return deviceRepository.findById(id);
    }

    public Device createDevice(DeviceDTO dto) {
        Device device = new Device();
        device.setName(dto.getName());
        device.setDescription(dto.getDescription());
        device.setMaxConsumption(dto.getMaxConsumption());
        Device saved = deviceRepository.save(device);

        // Publish DEVICE_CREATED event for synchronization
        eventPublisher.publishDeviceCreated(saved.getId(), saved.getName(), saved.getMaxConsumption());

        return saved;
    }

    public Device updateDevice(UUID id, DeviceDTO dto) {
        return deviceRepository.findById(id)
                .map(existing -> {
                    existing.setName(dto.getName());
                    existing.setDescription(dto.getDescription());
                    existing.setMaxConsumption(dto.getMaxConsumption());
                    Device updated = deviceRepository.save(existing);

                    // Publish DEVICE_UPDATED event for synchronization
                    eventPublisher.publishDeviceUpdated(updated.getId(), updated.getName(),
                            updated.getMaxConsumption());

                    return updated;
                })
                .orElseThrow(() -> new RuntimeException("Device not found"));
    }

    public void deleteDevice(UUID id) {
        // Publish DEVICE_DELETED event before deletion
        eventPublisher.publishDeviceDeleted(id);

        deviceRepository.deleteById(id);
    }

    @Transactional
    public DeviceMapping assignDeviceToUser(UUID deviceId, UUID userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("Device not found"));

        UserIds user = userIdsRepository.findAll().stream()
                .filter(u -> u.getUserId().equals(userId))
                .findFirst()
                .orElseGet(() -> {
                    UserIds newUser = new UserIds();
                    newUser.setUserId(userId);
                    return userIdsRepository.save(newUser);
                });

        boolean exists = mappingRepository.findAll().stream()
                .anyMatch(m -> m.getDevice().equals(device) && m.getUser().equals(user));

        if (exists)
            throw new RuntimeException("User already assigned to this device");

        DeviceMapping mapping = DeviceMapping.builder()
                .device(device)
                .user(user)
                .build();

        DeviceMapping saved = mappingRepository.save(mapping);

        // 🔹 Trimitem eveniment RabbitMQ
        /// eventPublisher.publishDeviceAssigned(deviceId.toString(),
        // userId.toString());

        return saved;
    }

    @Transactional
    public void unassignDeviceFromUser(UUID deviceId, UUID userId) {
        List<DeviceMapping> mappings = mappingRepository.findAll().stream()
                .filter(m -> m.getDevice().getId().equals(deviceId)
                        && m.getUser().getUserId().equals(userId))
                .toList();

        if (mappings.isEmpty())
            throw new RuntimeException("Mapping not found");

        mappingRepository.deleteAll(mappings);

        /// eventPublisher.publishDeviceUnassigned(deviceId.toString(),
        /// userId.toString());
    }

    public List<Device> getDevicesByUserId1(UUID userId) {
        return mappingRepository.findAll().stream()
                .filter(m -> m.getUser().getUserId().equals(userId))
                .map(DeviceMapping::getDevice)
                .distinct()
                .collect(Collectors.toList());
    }

    // @Transactional(readOnly = true)
    // public List<DeviceViewDTO> getDevicesByUserId(UUID userId) {
    //
    // // ✅ PASUL 1: Interogare eficientă: Găsește doar mapările necesare în DB
    // List<DeviceMapping> mappings = mappingRepository.findByUser_UserId(userId);
    //
    // // PASUL 2: Mapează și returnează dispozitivele (în memorie, dar pe un set
    // mic de date)
    // return mappings.stream()
    // .map(DeviceMapping::getDevice)
    // .distinct()
    // .collect(Collectors.toList());
    // }

    @Transactional(readOnly = true)
    public List<DeviceViewDTO> getDevicesByUserId(UUID userId) {

        List<DeviceMapping> userMappings = mappingRepository.findByUser_UserId(userId);

        if (userMappings.isEmpty()) {
            return Collections.emptyList();
        }

        String currentUsername = userIdsRepository.findByUserId(userId)
                .map(UserIds::getUsername)
                .orElse("Unknown User");

        return userMappings.stream()
                .map(DeviceMapping::getDevice)
                .distinct()
                .map(device -> {
                    return new DeviceViewDTO(
                            device.getId(),
                            device.getName(),
                            device.getDescription(),
                            device.getMaxConsumption(),
                            List.of(currentUsername));
                }).toList();
    }

    @Transactional
    public void removeUserFromAllDevices(UUID userId) {
        List<DeviceMapping> mappings = mappingRepository.findAll().stream()
                .filter(m -> m.getUser().getUserId().equals(userId))
                .toList();

        mappingRepository.deleteAll(mappings);
        System.out.println("🧹 Removed user " + userId + " from all devices");
    }
}
