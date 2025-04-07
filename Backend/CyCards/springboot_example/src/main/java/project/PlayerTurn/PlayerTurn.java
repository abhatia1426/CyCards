package project.PlayerTurn;

import java.time.LocalDateTime;

public class PlayerTurn {
    private String playerId;
    private String action;
    private LocalDateTime timestamp;
    private String gameId;

    public PlayerTurn() {
    }

    public PlayerTurn(String playerId, String action, String gameId) {
        this.playerId = playerId;
        this.action = action;
        this.gameId = gameId;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public String getPlayerId() { return playerId; }
    public void setPlayerId(String playerId) { this.playerId = playerId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getGameId() { return gameId; }
    public void setGameId(String gameId) { this.gameId = gameId; }
}