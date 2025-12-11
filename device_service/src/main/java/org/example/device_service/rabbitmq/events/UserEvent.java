package org.example.device_service.rabbitmq.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserEvent implements Serializable {
    private String eventType; // USER_REGISTERED, USER_UPDATED, USER_DELETED
    private UUID userId;
    private String username;
}
