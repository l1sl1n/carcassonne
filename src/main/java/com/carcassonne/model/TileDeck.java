package com.carcassonne.model;

import java.util.*;

public class TileDeck {
    private final Deque<Tile> deck = new ArrayDeque<>();

    public TileDeck(long seed) {
        List<Tile> base = new ArrayList<>(TileSet.standard());
        Collections.shuffle(base, new Random(seed));
        deck.addAll(base);
    }

    public TileDeck(List<Tile> ordered) { deck.addAll(ordered); }

    public Tile draw() { return deck.pollFirst(); }
    public int size() { return deck.size(); }
    public List<Tile> remaining() { return new ArrayList<>(deck); }
}