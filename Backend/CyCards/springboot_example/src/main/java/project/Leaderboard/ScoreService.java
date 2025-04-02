package project.Leaderboard;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.logging.Logger;

@Service
public class ScoreService {

    private static final Logger LOGGER = Logger.getLogger(ScoreService.class.getName());

    @Autowired
    private ScoreRepository scoreRepository;

    public Score createScore(String playerId, String lobbyId, int points) {
        Score score = new Score();
        score.setPlayerId(playerId);
        score.setLobbyId(lobbyId);
        score.setPoints(points);
        score.setTimestamp(System.currentTimeMillis());
        return scoreRepository.save(score);
    }

    public List<Score> getLeaderboard(String lobbyId) {
        List<Score> leaderboard = scoreRepository.findByLobbyIdOrderByPointsDesc(lobbyId);
        if (!leaderboard.isEmpty()) {
            Score topScore = leaderboard.get(0);
            LOGGER.info("Top score in lobby " + lobbyId + " is " + topScore.getPoints() + " points");
        }
        return leaderboard;
    }

    public List<Score> getPlayerScores(String playerId) {
        return scoreRepository.findByPlayerId(playerId);
    }
}