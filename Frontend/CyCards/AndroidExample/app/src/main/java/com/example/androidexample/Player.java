package com.example.androidexample;

public class Player {
    public String username;
    public boolean ready;
    public boolean isHost;

    public Player(String username, boolean ready, boolean isHost) {
        this.username = username;
        this.ready = ready;
        this.isHost = isHost;
    }
}
