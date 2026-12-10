// Тесты сохранения JSON
package com.carcassonne;

import com.carcassonne.engine.GameEngine;
import com.carcassonne.engine.Move;
import com.carcassonne.io.GameSerializer;
import com.carcassonne.model.Player;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.nio.file.Files;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SerializationTest {
    @Test void roundTripKeepsScores() throws Exception {
        GameEngine e = new GameEngine(List.of(new Player("A"), new Player("B")), 42L);
        e.playMove(Move.simple(e.validPlacements().iterator().next(), 0));
        File f = Files.createTempFile("carc", ".json").toFile();
        GameSerializer.save(e, f);
        GameEngine loaded = GameSerializer.load(f);
        assertEquals(e.state().players().get(0).score(), loaded.state().players().get(0).score());
        assertEquals(e.state().players().get(1).score(), loaded.state().players().get(1).score());
        f.delete();
    }

    @Test void roundTripKeepsBoardSize() throws Exception {
        GameEngine e = new GameEngine(List.of(new Player("A")), 1L);
        e.playMove(Move.simple(e.validPlacements().iterator().next(), 0));
        File f = Files.createTempFile("carc", ".json").toFile();
        GameSerializer.save(e, f);
        GameEngine loaded = GameSerializer.load(f);
        assertEquals(e.state().board().size(), loaded.state().board().size());
        f.delete();
    }
}