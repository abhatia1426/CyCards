package com.example.androidexample;

public class LeaderboardEntry {

    public int id;
    public String playerId;
    public int lobbyId;
    public int points;
    public String timestamp;

    public LeaderboardEntry(int id, String playerId, int lobbyId, int points, String timestamp) {
        this.id = id;
        this.playerId = playerId;
        this.lobbyId = lobbyId;
        this.points = points;
        this.timestamp = timestamp;
    }
}
