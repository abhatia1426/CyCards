package com.example.androidexample;

import java.util.List;

public class Lobby {
    public int id;
    public String lobby_update;
    public String invitation_code;
    public List<Player> players;
    public String status;

    public static class Player {
        public String username;
        public boolean ready;
        public boolean is_host;
    }
}
