package org.example.chat_service.dtos;

import java.io.Serializable;
import lombok.*;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ChatMessageDTO implements Serializable {
    private String senderId;
    private String recipientId;
    private String content;
    private Long timestamp;
    @com.fasterxml.jackson.annotation.JsonProperty("isAdmin")
    private boolean isAdmin;

    @Override
    public String toString() {
        return "ChatMessageDTO{" +
                "senderId='" + senderId + '\'' +
                ", recipientId='" + recipientId + '\'' +
                ", content='" + content + '\'' +
                ", timestamp=" + timestamp +
                ", isAdmin=" + isAdmin +
                '}';
    }
}

