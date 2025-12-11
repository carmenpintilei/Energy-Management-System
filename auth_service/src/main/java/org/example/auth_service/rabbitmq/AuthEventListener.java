package org.example.auth_service.rabbitmq;

import org.example.auth_service.entities.AuthUser;
import org.example.auth_service.repositories.AuthUserRepository;
// *️⃣ NOU: Importă clasa de eveniment pe care o trimiți
import org.example.auth_service.rabbitmq.events.UserEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class AuthEventListener {

    private final AuthUserRepository authUserRepository;

    public AuthEventListener(AuthUserRepository authUserRepository) {
        this.authUserRepository = authUserRepository;
    }

    @Transactional
    @RabbitListener(queues = "sync_auth_queue")
    public void handleEvent(UserEvent event) {
        String eventType = event.getEventType();

        if (eventType == null) {
            System.err.println(" [AUTH] Eveniment primit fără eventType valid.");
            return;
        }

        switch (eventType) {
            case "USER_UPDATED" -> handleUserUpdated(event);
            case "USER_DELETED" -> handleUserDeleted(event);
            default -> System.out.println(" [AUTH] Eveniment necunoscut: " + eventType);
        }
    }

    private void handleUserUpdated(UserEvent event) {
        UUID userId = event.getUserId();
        String newUsername = event.getUsername();

        if (userId == null) {
            System.err.println(" [AUTH] USER_UPDATED primit fără ID valid.");
            return;
        }

        Optional<AuthUser> optionalUser = authUserRepository.findByUserId(userId);
        if (optionalUser.isEmpty()) {
            System.out.println(" [AUTH] User not found for USER_UPDATED: " + userId);
            return;
        }

        AuthUser user = optionalUser.get();
        user.setUsername(newUsername);
        authUserRepository.save(user);

        System.out.println(" [AUTH] Username actualizat la: " + newUsername);
    }

    private void handleUserDeleted(UserEvent event) {
        UUID userId = event.getUserId();

        if (userId == null) {
            System.err.println(" [AUTH] USER_DELETED primit fără ID valid.");
            return;
        }

        Optional<AuthUser> optionalUser = authUserRepository.findByUserId(userId);
        if (optionalUser.isPresent()) {
            authUserRepository.delete(optionalUser.get());
            System.out.println(" [AUTH] User " + userId + " sters din baza de date Auth.");
        } else {
            System.out.println(" [AUTH] USER_DELETED primit dar userul nu exista: " + userId);
        }
    }
}