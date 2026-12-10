package com.carcassonne.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Тайл игры Каркассон. Содержит 4 стороны и флаг наличия монастыря.
 */
public final class Tile {
    private final int id;
    private final TileSide[] sides;
    private final boolean monastery;

    public Tile(int id, TileSide n, TileSide e, TileSide s, TileSide w, boolean monastery) {
        this.id = id;
        this.sides = new TileSide[]{n, e, s, w};
        this.monastery = monastery;
    }

    public int id() { return id; }
    public boolean hasMonastery() { return monastery; }
    public TileSide side(Direction d) { return sides[d.ordinal()]; }

    /**
     * Поворачивает тайл на заданное количество раз (90 градусов за раз).
     * @param times количество поворотов (0-3)
     * @return новый повернутый тайл
     */
    public Tile rotate(int times) {
        int r = ((times % 4) + 4) % 4;
        TileSide[] out = new TileSide[4];
        for (Direction d : Direction.values()) {
            out[d.ordinal()] = sides[d.rotate(-r).ordinal()];
        }
        return new Tile(id, out[0], out[1], out[2], out[3], monastery);
    }

    public List<List<Direction>> roadSegments() {
        List<Direction> dirs = collect(TileSide.ROAD);
        if (dirs.isEmpty()) return List.of();
        if (dirs.size() <= 2) return List.of(dirs);
        List<List<Direction>> res = new ArrayList<>();
        for (Direction d : dirs) res.add(List.of(d));
        return res;
    }

    public List<List<Direction>> citySegments() {
        List<Direction> dirs = collect(TileSide.CITY);
        return dirs.isEmpty() ? List.of() : List.of(dirs);
    }

    public List<List<Direction>> fieldSegments() {
        List<Direction> dirs = collect(TileSide.FIELD);
        return dirs.isEmpty() ? List.of() : List.of(dirs);
    }

    private List<Direction> collect(TileSide side) {
        List<Direction> dirs = new ArrayList<>();
        for (Direction d : Direction.values()) if (side(d) == side) dirs.add(d);
        return dirs;
    }

    public List<List<Direction>> segments(FeatureType type) {
        return switch (type) {
            case ROAD -> roadSegments();
            case CITY -> citySegments();
            case FIELD -> fieldSegments();
            case MONASTERY -> List.of();
        };
    }
}