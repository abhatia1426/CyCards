package project.websocket;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessageEntity, Long> {

    // Find messages for a specific game
    List<ChatMessageEntity> findByGameIdOrderBySentAtAsc(Long gameId);

    // Find most recent messages for a game (limit to 50)
    @Query(value = "SELECT * FROM chat_messages WHERE game_id = :gameId ORDER BY sent_at DESC LIMIT 50", nativeQuery = true)
    List<ChatMessageEntity> findRecentMessagesByGameId(@Param("gameId") Long gameId);
}