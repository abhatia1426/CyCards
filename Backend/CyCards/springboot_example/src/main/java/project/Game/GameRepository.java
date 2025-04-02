package project.Game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for accessing Game entities.
 */
@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    /**
     * Find games by status.
     */
    List<Game> findByStatus(Game.GameStatus status);

    /**
     * Find games by creator ID.
     */
    List<Game> findByCreatorId(Long creatorId);

    /**
     * Find game by invitation code.
     */
    Optional<Game> findByInvitationCode(String invitationCode);

    /**
     * Find games with a specific player.
     */
    @Query("SELECT g FROM Game g JOIN g.players p WHERE p.id = :userId")
    List<Game> findGamesWithPlayer(@Param("userId") Long userId);

    /**
     * Find active games for a player (games in progress).
     */
    @Query("SELECT g FROM Game g JOIN g.players p WHERE p.id = :userId AND g.status = 'IN_PROGRESS'")
    List<Game> findActiveGamesForPlayer(@Param("userId") Long userId);

    /**
     * Find completed games for a player.
     */
    @Query("SELECT g FROM Game g JOIN g.players p WHERE p.id = :userId AND g.status = 'COMPLETED'")
    List<Game> findCompletedGamesForPlayer(@Param("userId") Long userId);

    /**
     * Find games where it's the player's turn.
     */
    @Query("SELECT g FROM Game g WHERE g.currentPlayerId = :userId AND g.status = 'IN_PROGRESS'")
    List<Game> findGamesWithPlayerTurn(@Param("userId") Long userId);

    /**
     * Find games won by a player.
     */
    List<Game> findByWinnerId(Long winnerId);

    /**
     * Find open games that can be joined.
     */
    @Query("SELECT g FROM Game g WHERE g.status = 'WAITING' AND SIZE(g.players) < g.maxPlayers")
    List<Game> findOpenGames();
}