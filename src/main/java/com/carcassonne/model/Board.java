package com.carcassonne.model;

import java.util.*;

/**
 * Игровое поле, представляющее собой разреженную карту тайлов.
 */
public class Board {
    private final Map<Position, Tile> tiles = new HashMap<>();

    /**
     * Проверяет, пуста ли клетка по указанным координатам.
     * @param p координаты
     * @return true, если клетка пуста
     */
    public boolean isEmpty(Position p) { return !tiles.containsKey(p); }

    /**
     * Возвращает тайл по указанным координатам.
     * @param p координаты
     * @return тайл или null
     */
    public Tile get(Position p) { return tiles.get(p); }

    /**
     * Устанавливает тайл на указанные координаты.
     * @param p координаты
     * @param t тайл
     */
    public void place(Position p, Tile t) { tiles.put(p, t); }

    /**
     * Удаляет тайл с поля.
     * @param p координаты
     */
    public void remove(Position p) { tiles.remove(p); }

    /**
     * Возвращает неизменяемую карту всех выставленных тайлов.
     * @return карта тайлов
     */
    public Map<Position, Tile> tiles() { return Collections.unmodifiableMap(tiles); }

    /**
     * Возвращает количество тайлов на поле.
     * @return количество тайлов
     */
    public int size() { return tiles.size(); }

    /**
     * Проверяет, есть ли у клетки соседние выставленные тайлы.
     * @param p координаты
     * @return true, если есть сосед
     */
    public boolean hasNeighbor(Position p) {
        for (Direction d : Direction.values()) if (tiles.containsKey(p.neighbor(d))) return true;
        return false;
    }

    /**
     * Проверяет совместимость сторон нового тайла с соседями.
     * @param p координаты
     * @param t тайл
     * @return true, если стороны совместимы
     */
    public boolean isEdgeCompatible(Position p, Tile t) {
        for (Direction d : Direction.values()) {
            Tile n = tiles.get(p.neighbor(d));
            if (n != null && t.side(d) != n.side(d.opposite())) return false;
        }
        return true;
    }

    /**
     * Возвращает множество допустимых координат для установки тайла.
     * @param t тайл
     * @return множество координат
     */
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

    /**
     * Проверяет, окружен ли монастырь 8 тайлами.
     * @param p координаты
     * @return true, если завершен
     */
    public boolean isMonasteryComplete(Position p) {
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++)
                if (!tiles.containsKey(new Position(p.x() + dx, p.y() + dy))) return false;
        return true;
    }
}