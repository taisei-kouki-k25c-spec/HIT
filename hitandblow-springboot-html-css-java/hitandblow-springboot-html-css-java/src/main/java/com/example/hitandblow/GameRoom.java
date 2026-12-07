package com.example.hitandblow;

import java.util.ArrayList;
import java.util.List;

public class GameRoom {
    public final String id;
    public final List<Player> players = new ArrayList<>();
    public boolean finished = false;
    public String message = "2人そろうとゲームを開始できます。";

    public GameRoom(String id) { this.id = id; }

    public static class Player {
        public final String id;
        public final String name;
        public String secret;
        public int attempts = 0;
        public final List<String> history = new ArrayList<>();
        public Player(String id, String name) { this.id = id; this.name = name; }
    }
}
