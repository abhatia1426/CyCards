package project.PlayerTurn;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class GameService {
    private final Map<String, PlayerTurn> lastTurns = new HashMap<>();

    public void updateLastTurn(PlayerTurn turn) {
        lastTurns.put(turn.getGameId() + "_" + turn.getPlayerId(), turn);
    }

    public PlayerTurn getLastTurn(String gameId, String playerId) {
        return lastTurns.get(gameId + "_" + playerId);
    }
}