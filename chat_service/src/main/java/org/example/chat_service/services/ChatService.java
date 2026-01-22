package org.example.chat_service.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.chat_service.config.RabbitMQConfig;
import org.example.chat_service.dtos.ChatMessageDTO;
import org.example.chat_service.entities.Chat;
import org.example.chat_service.repositories.ChatRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import java.util.List;

@Service
public class ChatService {
    private final ChatRepository chatRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

    public ChatService(ChatRepository chatRepository, RabbitTemplate rabbitTemplate) {
        this.chatRepository = chatRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMQConfig.CHAT_INPUT_QUEUE)
    public void processIncomingMessage(ChatMessageDTO messageDTO) {
        if (messageDTO.getSenderId() == null || messageDTO.getRecipientId() == null) {
            return;
        }

        try {
            Chat userMessage = new Chat(
                    messageDTO.getSenderId(),
                    messageDTO.getRecipientId(),
                    messageDTO.getContent(),
                    messageDTO.getTimestamp(),
                    messageDTO.isAdmin());
            chatRepository.save(userMessage);
        } catch (Exception e) {
            // Log the error but continue processing - don't block the chat
            System.err.println("Failed to save chat message to DB: " + e.getMessage());
        }

        // Always send to output queue so user sees their message
        rabbitTemplate.convertAndSend(RabbitMQConfig.CHAT_OUTPUT_QUEUE, messageDTO);

        if (!messageDTO.isAdmin()) {
            String lowerContent = messageDTO.getContent().toLowerCase();
            String replyContent = null;

            if (lowerContent.contains("price") || lowerContent.contains("cost")) {
                replyContent = "We offer flexible plans: the Basic tier is free, while our Premium Monitoring service is just $15/month.";

            } else if (lowerContent.contains("contact") || lowerContent.contains("support")) {
                replyContent = "Need help? You can reach our technical team at support@energy-monitor.io or via our live chat.";

            } else if (lowerContent.contains("address") || lowerContent.contains("location")) {
                replyContent = "Visit us at 10 Energy Street, Tech District. We would love to discuss your energy efficiency in person!";

            } else if (lowerContent.contains("hours") || lowerContent.contains("schedule")) {
                replyContent = "The monitoring system is active 24/7. Our human consultants are available Monday to Friday, 9 AM - 6 PM.";

            } else if (lowerContent.contains("register") || lowerContent.contains("sign up")) {
                replyContent = "Joining is easy! Just click the 'Sign Up' button on the homepage to start managing your devices.";

            } else if (lowerContent.contains("login") || lowerContent.contains("sign in")) {
                replyContent = "Trouble logging in? Please double-check your credentials or use the 'Forgot Password' link to reset it.";

            } else if (lowerContent.contains("services") || lowerContent.contains("capabilities")) {
                replyContent = "We specialize in real-time energy tracking, remote device management, and smart overconsumption alerts.";

            } else if (lowerContent.contains("website") || lowerContent.contains("link")) {
                replyContent = "Explore our full range of features and documentation on our official site: www.energy-monitor-pro.com.";

            } else if (lowerContent.contains("phone") || lowerContent.contains("call")) {
                replyContent = "For urgent matters, give us a call at +1-800-ENERGY-PRO. We are happy to assist you.";

            } else if (lowerContent.contains("help")) {
                replyContent = "I can guide you with info on: accounts, pricing, location, schedules, or services. What's on your mind?";

            } else {
                replyContent = callGeminiAI(messageDTO.getContent());
            }

            if (replyContent != null) {
                // Truncate if too long (safety for DB)
                if (replyContent.length() > 900) {
                    replyContent = replyContent.substring(0, 897) + "...";
                }

                // Build reply DTO
                ChatMessageDTO replyDTO = new ChatMessageDTO();
                replyDTO.setSenderId("admin");
                replyDTO.setRecipientId(messageDTO.getSenderId());
                replyDTO.setContent(replyContent);
                replyDTO.setTimestamp(System.currentTimeMillis());
                replyDTO.setAdmin(true);

                // Send to RabbitMQ FIRST (so user sees reply immediately)
                System.out.println(" [ChatService] Sending admin reply to output queue");
                rabbitTemplate.convertAndSend(RabbitMQConfig.CHAT_OUTPUT_QUEUE, replyDTO);

                // Then save to DB (if this fails, at least the message was sent)
                try {
                    Chat replyMessage = new Chat(
                            "admin",
                            messageDTO.getSenderId(),
                            replyContent,
                            System.currentTimeMillis(),
                            true);
                    chatRepository.save(replyMessage);
                } catch (Exception e) {
                    System.err.println(" [ChatService] Failed to save reply to DB: " + e.getMessage());
                }
            } else {
                System.out.println(" [ChatService] No reply generated for message: " + messageDTO.getContent());
            }
        }
    }

    private String callGeminiAI(String prompt) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            String systemInstruction = " Respond in a single short sentence.";
            String requestBody = "{\"contents\": [{\"parts\": [{\"text\": \"" + escapeJson(prompt + systemInstruction)
                    + "\"}]}]}";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-goog-api-key", geminiApiKey);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(GEMINI_URL, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.getBody());
                String text = root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();

                if (text.length() > 950) {
                    return text.substring(0, 950) + "...";
                }
                return text;
            }
        } catch (HttpClientErrorException e) {
            return "Error from AI: " + e.getStatusCode() + " - " + e.getResponseBodyAsString();
        } catch (Exception e) {
            return "I'm having trouble connecting to my AI brain right now: " + e.getMessage()
                    + (e.getCause() != null ? " Caused by: " + e.getCause() : "");
        }
        return "I didn't understand that.";
    }

    private String escapeJson(String text) {
        return text.replace("\"", "\\\"").replace("\n", " ");
    }

    public List<Chat> getChatHistory(String userId1, String userId2) {
        return chatRepository.findChatHistory(userId1, userId2);
    }
}
