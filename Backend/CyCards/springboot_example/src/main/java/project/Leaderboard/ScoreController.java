package project.Leaderboard;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/leaderboard")
public class ScoreController {

    private static final Logger LOGGER = Logger.getLogger(ScoreController.class.getName());

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private ScoreRepository scoreRepository;

    // GET: Fetch leaderboard for a lobby
    @GetMapping("/lobby/{lobbyId}")
    public ResponseEntity<?> getLeaderboard(@PathVariable String lobbyId) {
        LOGGER.info("Fetching leaderboard for lobby: " + lobbyId);
        List<Score> leaderboard = scoreService.getLeaderboard(lobbyId);
        if (leaderboard.isEmpty()) {
            LOGGER.warning("No scores found for lobby " + lobbyId);
            return ResponseEntity.badRequest().body("{\"message\":\"No scores found for lobby\"}");
        }
        // Use getPoints(), getTimestamp(), and getLobbyId() for the top score
        Score topScore = leaderboard.get(0);
        LOGGER.info("Top score in lobby " + topScore.getLobbyId() + " is " + topScore.getPoints() +
                " points by player " + topScore.getPlayerId() +
                " at timestamp " + topScore.getTimestamp());
        // Optional: Verify all scores belong to the requested lobby
        for (Score score : leaderboard) {
            if (!score.getLobbyId().equals(lobbyId)) {
                LOGGER.warning("Score with ID " + score.getId() + " has mismatched lobby ID: " + score.getLobbyId());
            }
        }
        return ResponseEntity.ok(leaderboard);
    }

    // GET: Fetch scores for a player
    @GetMapping("/player/{playerId}")
    public ResponseEntity<?> getPlayerScores(@PathVariable String playerId) {
        LOGGER.info("Fetching scores for player: " + playerId);
        List<Score> scores = scoreService.getPlayerScores(playerId);
        if (scores.isEmpty()) {
            LOGGER.warning("No scores found for player " + playerId);
            return ResponseEntity.badRequest().body("{\"message\":\"No scores found for player\"}");
        }
        return ResponseEntity.ok(scores);
    }

    // POST: Create a new score
    @PostMapping
    public ResponseEntity<?> createScore(
            @RequestParam String playerId,
            @RequestParam String lobbyId,
            @RequestParam int points) {
        LOGGER.info("Creating new score for player: " + playerId + " in lobby: " + lobbyId);
        if (playerId == null || lobbyId == null || points < 0) {
            LOGGER.warning("Invalid score data");
            return ResponseEntity.badRequest().body("{\"message\":\"Invalid score data\"}");
        }
        Score savedScore = scoreService.createScore(playerId, lobbyId, points);
        LOGGER.info("Score created with ID: " + savedScore.getId());
        return ResponseEntity.ok("{\"message\":\"success\", \"id\":" + savedScore.getId() + "}");
    }

    // PUT: Update a score by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updateScore(@PathVariable Long id, @RequestParam int points) {
        LOGGER.info("Updating score with ID: " + id);
        Score existingScore = scoreRepository.findById(id).orElse(null);
        if (existingScore == null) {
            LOGGER.warning("Score with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Score not found\"}");
        }

        try {
            existingScore.setPoints(points);
            scoreRepository.save(existingScore);
            LOGGER.info("Score with ID " + id + " updated successfully");
            return ResponseEntity.ok("{\"message\":\"success\"}");
        } catch (Exception e) {
            LOGGER.severe("Error updating score with ID " + id + ": " + e.getMessage());
            throw e;
        }
    }

    // DELETE: Delete a score by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteScore(@PathVariable Long id) {
        LOGGER.info("Deleting score with ID: " + id);
        Score score = scoreRepository.findById(id).orElse(null);
        if (score == null) {
            LOGGER.warning("Score with ID " + id + " not found");
            return ResponseEntity.badRequest().body("{\"message\":\"Score not found\"}");
        }
        scoreRepository.deleteById(id);
        LOGGER.info("Score with ID " + id + " deleted successfully");
        return ResponseEntity.ok("{\"message\":\"success\"}");
    }

}