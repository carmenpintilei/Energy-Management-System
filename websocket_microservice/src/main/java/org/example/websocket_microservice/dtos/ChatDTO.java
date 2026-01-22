package org.example.websocket_microservice.dtos;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ChatDTO implements Serializable {
    private String senderId;
    private String recipientId;
    private String content;
    private Long timestamp;
    @JsonProperty("isAdmin")
    private boolean isAdmin;

    @Override
    public String toString() {
        return "ChatDTO{" +
                "senderId='" + senderId + '\'' +
                ", recipientId='" + recipientId + '\'' +
                ", content='" + content + '\'' +
                ", timestamp=" + timestamp +
                ", isAdmin=" + isAdmin +
                '}';
    }
}
