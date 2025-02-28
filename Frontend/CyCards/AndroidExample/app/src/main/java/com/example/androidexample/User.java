package com.example.androidexample;

public class User {
    private int id;
    private String username;
    private String email;
    private String password;
    private boolean active;

    // Constructor
    public User(int id, String username, String email, String password, boolean active) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.active = active;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {   // ✅ Add this method
        return email;
    }

    public String getPassword() {  // ✅ Add this method
        return password;
    }

    public boolean isActive() {   // ✅ Add this method
        return active;
    }
}
