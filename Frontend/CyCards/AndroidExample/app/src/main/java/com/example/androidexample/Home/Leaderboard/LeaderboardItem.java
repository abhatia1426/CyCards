package com.example.androidexample.Home.Leaderboard;

public class LeaderboardItem {
    private final String username;
    private final String profileImage;
    private final int gamesWon;

    public LeaderboardItem(String username, String profileImage, int gamesWon) {
        this.username = username;
        this.profileImage = profileImage;
        this.gamesWon = gamesWon;
    }

    public String getUsername() {
        return username;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public int getGamesWon() {
        return gamesWon;
    }
}
