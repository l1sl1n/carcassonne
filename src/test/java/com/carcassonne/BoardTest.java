package com.carcassonne;

import com.carcassonne.model.*;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    @Test void emptyBoardOnlyHasOrigin() {
        Board b = new Board();
        Tile t = new Tile(1, TileSide.CITY, TileSide.FIELD, TileSide.ROAD, TileSide.FIELD, false);
        assertEquals(Set.of(new Position(0, 0)), b.validPlacements(t));
    }

    @Test void incompatibleEdgeDetected() {
        Board b = new Board();
        b.place(new Position(0, 0), new Tile(1, TileSide.CITY, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, false));
        Tile second = new Tile(2, TileSide.FIELD, TileSide.ROAD, TileSide.FIELD, TileSide.FIELD, false);
        assertFalse(b.isEdgeCompatible(new Position(0, 1), second));
    }

    @Test void compatibleEdgeAccepted() {
        Board b = new Board();
        // Первый тайл: Север = CITY
        b.place(new Position(0, 0), new Tile(1, TileSide.CITY, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, false));
        // Второй тайл: Юг (South) = CITY, чтобы он совпал с Севером первого тайла
        Tile second = new Tile(2, TileSide.FIELD, TileSide.FIELD, TileSide.CITY, TileSide.FIELD, false);
        assertTrue(b.isEdgeCompatible(new Position(0, 1), second));
    }

    @Test void monasteryIncompleteWhenEmpty() {
        Board b = new Board();
        b.place(new Position(0, 0), new Tile(1, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, true));
        assertFalse(b.isMonasteryComplete(new Position(0, 0)));
    }

    @Test void monasteryCompleteWhenSurrounded() {
        Board b = new Board();
        Tile f = new Tile(1, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, TileSide.FIELD, true);
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++)
                b.place(new Position(dx, dy), f);
        assertTrue(b.isMonasteryComplete(new Position(0, 0)));
    }
}