package com.carcassonne;

import com.carcassonne.engine.*;
import com.carcassonne.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {
    private GameEngine make() { return new GameEngine(List.of(new Player("A"), new Player("B")), 42L); }

    @Test void fullGameDeterministicFromSeed() {
        GameEngine a = make(), b = make();
        while (!a.isOver()) {
            if (a.validPlacements().isEmpty()) { a.discardCurrentTile(); continue; }
            a.playMove(Move.simple(a.validPlacements().iterator().next(), 0));
        }
        while (!b.isOver()) {
            if (b.validPlacements().isEmpty()) { b.discardCurrentTile(); continue; }
            b.playMove(Move.simple(b.validPlacements().iterator().next(), 0));
        }
        for (int i = 0; i < a.state().players().size(); i++)
            assertEquals(a.state().players().get(i).score(), b.state().players().get(i).score());
    }

    @Test void invalidMoveOccupiedThrows() {
        GameEngine e = make();
        e.playMove(Move.simple(new Position(0, 0), 0));
        assertThrows(IllegalArgumentException.class,
                () -> e.playMove(Move.simple(new Position(0, 0), 0)));
    }

    @Test void invalidMoveNotAdjacentThrows() {
        GameEngine e = make();
        e.playMove(Move.simple(new Position(0, 0), 0));
        assertThrows(IllegalArgumentException.class,
                () -> e.playMove(Move.simple(new Position(5, 5), 0)));
    }

    @Test void firstTileOnlyAtOrigin() {
        GameEngine e = make();
        assertThrows(IllegalArgumentException.class,
                () -> e.playMove(Move.simple(new Position(3, 3), 0)));
    }

    @Test void playMoveAdvancesTurn() {
        GameEngine e = make();
        int t0 = e.state().turn();
        e.playMove(Move.simple(new Position(0, 0), 0));
        assertEquals(t0 + 1, e.state().turn());
    }
    @Test void cannotPlaceMeepleOnOccupiedFeature() {
        GameEngine e = make();
        e.playMove(new Move(new Position(0, 0), 0, FeatureType.FIELD, Direction.NORTH));
        assertThrows(IllegalArgumentException.class, () ->
                e.playMove(new Move(e.validPlacements().iterator().next(), 0, FeatureType.FIELD, Direction.SOUTH)));
    }

    @Test void discardTileAdvancesTurn() {
        GameEngine e = make();
        int t = e.state().turn();
        e.discardCurrentTile();
        assertEquals(t + 1, e.state().turn());
    }

    @Test void validPlacementsNotEmptyAtStart() {
        GameEngine e = make();
        assertFalse(e.validPlacements().isEmpty());
    }
}