// Locație: org.example.user_service.rabbitmq.UserEvent (sau events.UserEvent)
package org.example.user_service.rabbitmq.events; // Ajustează pachetul la structura ta

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor // Esențial pentru Jackson
public class UserEvent implements Serializable {
    private String eventType;
    private UUID userId;
    private String username;
}