// Улучшенная проверка меплов
package com.carcassonne.bot;

import com.carcassonne.engine.GameEngine;
import com.carcassonne.engine.Move;
import com.carcassonne.model.*;

import java.util.Set;

public class GreedyBot implements Bot {
    @Override
    public Move chooseMove(GameEngine engine) {
        Tile current = engine.currentTile();
        if (current == null) return null;
        Set<Position> positions = engine.validPlacements();
        if (positions.isEmpty()) return null;

        Move best = null;
        double bestScore = -1;

        for (Position pos : positions) {
            for (int rot = 0; rot < 4; rot++) {
                Tile rotated = current.rotate(rot);
                if (!engine.state().board().isEdgeCompatible(pos, rotated)) continue;
                double base = scoreTile(engine, pos, rotated);
                if (base > bestScore) { bestScore = base; best = Move.simple(pos, rot); }

                for (Direction d : Direction.values()) {
                    FeatureType ft = switch (rotated.side(d)) {
                        case ROAD -> FeatureType.ROAD;
                        case CITY -> FeatureType.CITY;
                        case FIELD -> FeatureType.FIELD;
                    };
                    if (engine.canPlaceMeeple(pos, rot, ft, d)) {
                        double s = base + bonus(ft);
                        if (s > bestScore) { bestScore = s; best = new Move(pos, rot, ft, d); }
                    }
                }
                if (rotated.hasMonastery() && engine.canPlaceMeeple(pos, rot, FeatureType.MONASTERY, null)) {
                    double s = base + 5;
                    if (s > bestScore) { bestScore = s; best = new Move(pos, rot, FeatureType.MONASTERY, null); }
                }
            }
        }
        return best;
    }

    private double scoreTile(GameEngine engine, Position pos, Tile tile) {
        double s = 0;
        for (Direction d : Direction.values()) {
            Tile n = engine.state().board().get(pos.neighbor(d));
            if (n != null && tile.side(d) == n.side(d.opposite())) {
                if (tile.side(d) == TileSide.ROAD) s += 1;
                if (tile.side(d) == TileSide.CITY) s += 2;
            }
        }
        return s;
    }

    private double bonus(FeatureType ft) {
        return switch (ft) {
            case CITY -> 4;
            case ROAD -> 2;
            case FIELD -> 0.5;
            case MONASTERY -> 5;
        };
    }
}