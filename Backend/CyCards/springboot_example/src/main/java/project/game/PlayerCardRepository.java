package project.game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import project.user.User;

import java.util.List;

@Repository
public interface PlayerCardRepository extends JpaRepository<PlayerCard, Long> {

    List<PlayerCard> findByUserAndGameId(User user, Long gameId);

    @Query("SELECT pc FROM PlayerCard pc WHERE pc.user.id = :userId AND pc.gameId = :gameId")
    List<PlayerCard> findByUserIdAndGameId(@Param("userId") Long userId, @Param("gameId") Long gameId);

    @Query("SELECT pc FROM PlayerCard pc WHERE pc.user.id = :userId AND pc.card.id = :cardId AND pc.gameId = :gameId")
    PlayerCard findByUserIdAndCardIdAndGameId(
            @Param("userId") Long userId,
            @Param("cardId") Long cardId,
            @Param("gameId") Long gameId);

    @Query("SELECT COUNT(pc) FROM PlayerCard pc WHERE pc.user.id = :userId AND pc.gameId = :gameId")
    int countCardsByUserIdAndGameId(@Param("userId") Long userId, @Param("gameId") Long gameId);

    List<PlayerCard> findByGameId(Long gameId);

    @Query("SELECT DISTINCT pc.user FROM PlayerCard pc WHERE pc.gameId = :gameId")
    List<User> findDistinctUsersByGameId(@Param("gameId") Long gameId);

    @Query("SELECT COUNT(pc) FROM PlayerCard pc WHERE pc.gameId = :gameId")
    int countCardsByGameId(@Param("gameId") Long gameId);

    @Query("SELECT DISTINCT pc.user.id FROM PlayerCard pc WHERE pc.gameId = :gameId")
    List<Long> findPlayerIdsInGame(@Param("gameId") Long gameId);

    void deleteByUserAndGameId(User user, Long gameId);

    void deleteByGameId(Long gameId);
}