package com.carcassonne.engine;

import com.carcassonne.model.Direction;
import com.carcassonne.model.FeatureType;
import com.carcassonne.model.Position;

public record Move(Position position, int rotation, FeatureType meepleType, Direction meepleDirection) {
    public static Move simple(Position p, int rot) { return new Move(p, rot, null, null); }
}