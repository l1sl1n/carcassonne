package com.carcassonne.io;

import com.carcassonne.engine.GameEngine;
import com.carcassonne.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class GameSerializer {
    private static final ObjectMapper M = new ObjectMapper();

    public static void save(GameEngine engine, File file) throws IOException {
        GameSnapshot snap = new GameSnapshot();
        for (Player p : engine.state().players()) {
            snap.playerNames.add(p.name());
            snap.playerScores.add(p.score());
        }
        snap.currentPlayer = engine.state().currentPlayer();
        snap.turn = engine.state().turn();
        snap.over = engine.isOver();
        if (engine.currentTile() != null) snap.currentTileId = engine.currentTile().id();

        for (var e : engine.state().board().tiles().entrySet()) {
            GameSnapshot.TileSnapshot ts = new GameSnapshot.TileSnapshot();
            ts.x = e.getKey().x(); ts.y = e.getKey().y(); ts.id = e.getValue().id();
            ts.n = e.getValue().side(Direction.NORTH).name();
            ts.e = e.getValue().side(Direction.EAST).name();
            ts.s = e.getValue().side(Direction.SOUTH).name();
            ts.w = e.getValue().side(Direction.WEST).name();
            ts.monastery = e.getValue().hasMonastery();
            snap.board.add(ts);
        }
        for (Tile t : engine.deckRemaining()) snap.deckTileIds.add(t.id());
        for (Meeple m : engine.state().meeples()) {
            GameSnapshot.MeepleSnapshot ms = new GameSnapshot.MeepleSnapshot();
            ms.player = m.playerIndex();
            ms.x = m.segment().position().x();
            ms.y = m.segment().position().y();
            ms.index = m.segment().index();
            ms.type = m.type().name();
            snap.meeples.add(ms);
        }
        M.writerWithDefaultPrettyPrinter().writeValue(file, snap);
    }

    public static GameEngine load(File file) throws IOException {
        GameSnapshot snap = M.readValue(file, GameSnapshot.class);
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < snap.playerNames.size(); i++) {
            Player p = new Player(snap.playerNames.get(i));
            p.setScore(snap.playerScores.get(i));
            players.add(p);
        }

        GameState state = new GameState(players);
        Map<Integer, Tile> byId = new HashMap<>();
        for (Tile t : TileSet.standard()) byId.put(t.id(), t);

        for (var ts : snap.board) {
            Tile t = new Tile(ts.id, TileSide.valueOf(ts.n), TileSide.valueOf(ts.e),
                    TileSide.valueOf(ts.s), TileSide.valueOf(ts.w), ts.monastery);
            state.placeTile(new Position(ts.x, ts.y), t);
        }

        List<Tile> deck = new ArrayList<>();
        for (int id : snap.deckTileIds) if (byId.get(id) != null) deck.add(byId.get(id));

        Tile current = snap.currentTileId >= 0 ? byId.get(snap.currentTileId) : null;
        GameEngine engine = new GameEngine(state, new TileDeck(deck), current);
        state.setCurrentPlayer(snap.currentPlayer);
        state.setTurn(snap.turn);

        for (var ms : snap.meeples) {
            FeatureType ft = FeatureType.valueOf(ms.type);
            SegmentKey key = new SegmentKey(new Position(ms.x, ms.y), ft, ms.index);
            state.uf().add(key);
            state.placeMeeple(new Meeple(ms.player, key, ft));
        }
        return engine;
    }
}