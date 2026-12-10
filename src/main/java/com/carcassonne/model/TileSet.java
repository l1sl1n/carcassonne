package com.carcassonne.model;

import java.util.*;

public final class TileSet {
    private TileSet() {}

    public static List<Tile> standard() {
        List<Tile> list = new ArrayList<>();
        int id = 0;
        for (int i = 0; i < 2; i++) list.add(new Tile(id++, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, true));
        for (int i = 0; i < 3; i++) list.add(new Tile(id++, TileSide.CITY, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, false));
        for (int i = 0; i < 2; i++) list.add(new Tile(id++, TileSide.CITY, TileSide.CITY, TileSide.FIELD, TileSide.FIELD, false));
        list.add(new Tile(id++, TileSide.CITY, TileSide.FIELD, TileSide.CITY, TileSide.FIELD, false));
        list.add(new Tile(id++, TileSide.CITY, TileSide.CITY, TileSide.CITY, TileSide.FIELD, false));
        for (int i = 0; i < 4; i++) list.add(new Tile(id++, TileSide.ROAD, TileSide.FIELD, TileSide.ROAD, TileSide.FIELD, false));
        for (int i = 0; i < 4; i++) list.add(new Tile(id++, TileSide.ROAD, TileSide.ROAD, TileSide.FIELD, TileSide.FIELD, false));
        for (int i = 0; i < 2; i++) list.add(new Tile(id++, TileSide.ROAD, TileSide.ROAD, TileSide.ROAD, TileSide.FIELD, false));
        list.add(new Tile(id++, TileSide.ROAD, TileSide.ROAD, TileSide.ROAD, TileSide.ROAD, false));
        for (int i = 0; i < 2; i++) list.add(new Tile(id++, TileSide.CITY, TileSide.ROAD, TileSide.FIELD, TileSide.ROAD, false));
        for (int i = 0; i < 2; i++) list.add(new Tile(id++, TileSide.CITY, TileSide.ROAD, TileSide.ROAD, TileSide.FIELD, false));
        for (int i = 0; i < 2; i++) list.add(new Tile(id++, TileSide.ROAD, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, false));
        return list;
    }
}