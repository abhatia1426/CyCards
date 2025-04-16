package project.Leaderboard;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ScoreRepository extends JpaRepository<Score, Long> {

    @Query("SELECT s FROM Score s WHERE s.lobbyId = :lobbyId ORDER BY s.points DESC")
    List<Score> findByLobbyIdOrderByPointsDesc(String lobbyId);

    List<Score> findByPlayerId(String playerId);
}