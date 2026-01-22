package org.example.chat_service.repositories;

import org.example.chat_service.entities.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

@Repository
public interface ChatRepository extends JpaRepository<Chat, String> {
    @Query("SELECT m FROM Chat m WHERE (m.senderId = :user1 AND m.recipientId = :user2) OR (m.senderId = :user2 AND m.recipientId = :user1) ORDER BY m.timestamp ASC")
    List<Chat> findChatHistory(@Param("user1") String user1, @Param("user2") String user2);
}

