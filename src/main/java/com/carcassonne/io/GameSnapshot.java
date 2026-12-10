package com.carcassonne.io;

import java.util.*;

public class GameSnapshot {
    public List<String> playerNames = new ArrayList<>();
    public List<Integer> playerScores = new ArrayList<>();
    public int currentPlayer;
    public int turn;
    public int currentTileId = -1;
    public List<TileSnapshot> board = new ArrayList<>();
    public List<Integer> deckTileIds = new ArrayList<>();
    public List<MeepleSnapshot> meeples = new ArrayList<>();
    public boolean over;

    public static class TileSnapshot {
        public int x, y, id;
        public String n, e, s, w;
        public boolean monastery;
    }

    public static class MeepleSnapshot {
        public int player, x, y, index;
        public String type;
    }
}