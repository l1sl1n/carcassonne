package com.carcassonne;

import com.carcassonne.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TileTest {
    private Tile t() { return new Tile(1, TileSide.CITY, TileSide.ROAD, TileSide.FIELD, TileSide.FIELD, false); }

    @Test void rotateZeroIsIdentity() {
        assertEquals(TileSide.CITY, t().rotate(0).side(Direction.NORTH));
    }

    @Test void rotate90CWMovesNorthToEast() {
        Tile r = t().rotate(1);
        assertEquals(TileSide.CITY, r.side(Direction.EAST));
        assertEquals(TileSide.ROAD, r.side(Direction.SOUTH));
        assertEquals(TileSide.FIELD, r.side(Direction.NORTH));
    }

    @Test void rotateFourTimesRestores() {
        Tile r = t().rotate(4);
        for (Direction d : Direction.values()) assertEquals(t().side(d), r.side(d));
    }

    @Test void rotateTwiceTwiceRestores() {
        Tile r = t().rotate(2).rotate(2);
        for (Direction d : Direction.values()) assertEquals(t().side(d), r.side(d));
    }

    @Test void oppositeIsInvolution() {
        for (Direction d : Direction.values()) assertEquals(d, d.opposite().opposite());
    }

    @Test void roadCrossHasFourSegments() {
        Tile cross = new Tile(1, TileSide.ROAD, TileSide.ROAD, TileSide.ROAD, TileSide.ROAD, false);
        assertEquals(4, cross.roadSegments().size());
    }

    @Test void roadStraightHasOneSegment() {
        Tile straight = new Tile(1, TileSide.ROAD, TileSide.FIELD, TileSide.ROAD, TileSide.FIELD, false);
        assertEquals(1, straight.roadSegments().size());
        assertEquals(2, straight.roadSegments().get(0).size());
    }

    @Test void monasteryFlagIsStored() {
        Tile m = new Tile(1, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, true);
        assertTrue(m.hasMonastery());
        assertFalse(t().hasMonastery());
    }
}