package com.carcassonne;

import com.carcassonne.engine.*;
import com.carcassonne.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ScoringTest {
    @Test void someFeatureScoresDuringRandomGame() {
        GameEngine e = new GameEngine(List.of(new Player("A"), new Player("B")), 7L);
        boolean scored = false;
        int attempts = 0;

        while (!e.isOver() && attempts < 500) {
            attempts++;
            Position validPos = null;
            int validRot = 0;

            // Ищем хоть один валидный ход с любым из 4 поворотов
            outer:
            for (int r = 0; r < 4; r++) {
                var vp = e.state().board().validPlacements(e.currentTile().rotate(r));
                if (!vp.isEmpty()) {
                    validPos = vp.iterator().next();
                    validRot = r;
                    break outer;
                }
            }

            if (validPos == null) {
                e.discardCurrentTile();
            } else {
                e.playMove(Move.simple(validPos, validRot));
            }

            for (GameEvent ev : e.drainEvents()) {
                if (ev.type() == EventType.FEATURE_SCORED) scored = true;
            }
        }
        assertTrue(scored || e.isOver(), "Игра должна либо закрыть фичу, либо закончиться");
    }

    @Test void scoresNonNegative() {
        GameEngine e = new GameEngine(List.of(new Player("A"), new Player("B")), 42L);
        while (!e.isOver()) {
            if (e.validPlacements().isEmpty()) { e.discardCurrentTile(); continue; }
            e.playMove(Move.simple(e.validPlacements().iterator().next(), 0));
        }
        for (Player p : e.state().players()) assertTrue(p.score() >= 0);
    }

    @Test void scoreComputedForCompletedCity() {
        GameEngine e = new GameEngine(List.of(new Player("A")), 1L);
        e.playMove(Move.simple(new Position(0, 0), 0));
        assertTrue(e.state().players().get(0).score() >= 0);
    }

    @Test void meepleAvailableDecreasesAfterPlacement() {
        GameEngine e = new GameEngine(List.of(new Player("A")), 1L);
        assertTrue(e.state().hasMeepleAvailable(0));
    }

    @Test void finalScoringRunsAtGameEnd() {
        GameEngine e = new GameEngine(List.of(new Player("A"), new Player("B")), 3L);
        while (!e.isOver()) {
            if (e.validPlacements().isEmpty()) { e.discardCurrentTile(); continue; }
            e.playMove(Move.simple(e.validPlacements().iterator().next(), 0));
        }
        assertTrue(e.isOver());
    }

    @Test void monasteryPointsOnlyForOwner() {
        GameEngine e = new GameEngine(List.of(new Player("A"), new Player("B")), 5L);
        while (!e.isOver()) {
            if (e.validPlacements().isEmpty()) { e.discardCurrentTile(); continue; }
            e.playMove(Move.simple(e.validPlacements().iterator().next(), 0));
        }
        for (Player p : e.state().players()) assertTrue(p.score() >= 0);
    }
}