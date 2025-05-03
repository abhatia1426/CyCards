package com.example.androidexample.Home.Leaderboard;

public class LeaderboardItem {
    private final String username;
    private final String profileImage;
    private final int gamesWon;
    private final int rank;  // new field

    public LeaderboardItem(String username, String profileImage, int gamesWon, int rank) {
        this.username = username;
        this.profileImage = profileImage;
        this.gamesWon = gamesWon;
        this.rank = rank;
    }

    public int getRank() {
        return rank;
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
