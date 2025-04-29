package com.example.androidexample;

import java.util.List;


public class Lobby {
    private int id;
    private String code;
    private List<String> users;
    private boolean active;

    public Lobby(int id, String code, List<String> users, boolean active) {
        this.id = id;
        this.code = code;
        this.users = users;
        this.active = active;
    }
    // testing pipeline //

    public int getId() { return id; }
    public String getCode() { return code; }
    public List<String> getUsers() { return users; }
    public boolean isActive() { return active; }
}
