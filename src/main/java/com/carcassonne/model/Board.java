package com.carcassonne.model;

import java.util.*;

public class Board {
    private final Map<Position, Tile> tiles = new HashMap<>();

    public boolean isEmpty(Position p) { return !tiles.containsKey(p); }
    public Tile get(Position p) { return tiles.get(p); }
    public void place(Position p, Tile t) { tiles.put(p, t); }
    public void remove(Position p) { tiles.remove(p); }
    public Map<Position, Tile> tiles() { return Collections.unmodifiableMap(tiles); }
    public int size() { return tiles.size(); }

    public boolean hasNeighbor(Position p) {
        for (Direction d : Direction.values()) if (tiles.containsKey(p.neighbor(d))) return true;
        return false;
    }

    public boolean isEdgeCompatible(Position p, Tile t) {
        for (Direction d : Direction.values()) {
            Tile n = tiles.get(p.neighbor(d));
            if (n != null && t.side(d) != n.side(d.opposite())) return false;
        }
        return true;
    }

    public Set<Position> validPlacements(Tile t) {
        Set<Position> out = new LinkedHashSet<>();
        if (tiles.isEmpty()) { out.add(new Position(0, 0)); return out; }
        for (Position p : tiles.keySet())
            for (Direction d : Direction.values()) {
                Position c = p.neighbor(d);
                if (!tiles.containsKey(c) && isEdgeCompatible(c, t)) out.add(c);
            }
        return out;
    }

    public boolean isMonasteryComplete(Position p) {
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++)
                if (!tiles.containsKey(new Position(p.x() + dx, p.y() + dy))) return false;
        return true;
    }
}