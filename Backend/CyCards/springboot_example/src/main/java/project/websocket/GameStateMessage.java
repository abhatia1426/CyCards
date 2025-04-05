package project.websocket;

import java.util.List;

public class GameStateMessage {
    private Long gameId;
    private String status;
    private List<String> players; // Usernames
    private Long currentPlayerId;

    public GameStateMessage() {
    }

    public GameStateMessage(Long gameId, String status, List<String> players, Long currentPlayerId) {
        this.gameId = gameId;
        this.status = status;
        this.players = players;
        this.currentPlayerId = currentPlayerId;
    }

    // Getters and Setters
    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<String> getPlayers() {
        return players;
    }

    public void setPlayers(List<String> players) {
        this.players = players;
    }

    public Long getCurrentPlayerId() {
        return currentPlayerId;
    }

    public void setCurrentPlayerId(Long currentPlayerId) {
        this.currentPlayerId = currentPlayerId;
    }
}