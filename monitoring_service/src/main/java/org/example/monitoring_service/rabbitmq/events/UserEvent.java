package org.example.monitoring_service.rabbitmq.events;

import java.io.Serializable;
import java.util.UUID;

// Trebuie să fie Serializable pentru a putea fi trimisă prin rețea
public class UserEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private UUID userId;
    private String username;
    private String eventType; // Ex: "USER_REGISTERED", "USER_UPDATED", "USER_DELETED"

    public UserEvent() {}

    // Asigurați-vă că includeți Getters & Setters pentru toate câmpurile
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    @Override
    public String toString() {
        return "UserEvent{" +
                "userId=" + userId +
                ", eventType='" + eventType + '\'' +
                '}';
    }
}