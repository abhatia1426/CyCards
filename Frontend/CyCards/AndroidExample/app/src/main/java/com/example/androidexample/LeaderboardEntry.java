package com.example.androidexample;

public class LeaderboardEntry {
    public int id;
    public String playerId;
    public int lobbyId;
    public int playerHand;
    public String timestamp;

    public LeaderboardEntry(int id, String playerId, int lobbyId, int playerHand, String timestamp) {
        this.id = id;
        this.playerId = playerId;
        this.lobbyId = lobbyId;
        this.playerHand = playerHand;
        this.timestamp = timestamp;
    }
}
