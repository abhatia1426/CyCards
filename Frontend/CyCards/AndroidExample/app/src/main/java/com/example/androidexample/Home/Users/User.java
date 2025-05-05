package com.example.androidexample.Home.Users;

public class User {
    private int id;
    private String username, email, password, profileImage;
    private boolean active;
    private Integer gamesWon;
    private String badgeName;

    public User(int id, String username, String email, String password, String profileImage,
                boolean active, int gamesWon, String badgeName) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.profileImage = profileImage;
        this.active = active;
        this.gamesWon = gamesWon;
        this.badgeName = badgeName;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getProfileImage() { return profileImage; }
    public boolean isActive() { return active; }
    public Integer getGamesWon() { return gamesWon; }
    public String getBadgeName() { return badgeName; }

    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }
    public void setActive(boolean active) { this.active = active; }
    public void setGamesWon(int gamesWon) { this.gamesWon = gamesWon; }
    public void setBadgeName(String badgeName) { this.badgeName = badgeName; }
}
