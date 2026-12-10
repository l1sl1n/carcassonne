package com.carcassonne.engine;

import com.carcassonne.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Движок игры. Управляет ходами, проверяет валидность и считает очки.
 * Не выводит ничего в консоль (отделен от вывода).
 */
public class GameEngine {
    private final GameState state;
    private final TileDeck deck;
    private final List<GameEvent> events = new ArrayList<>();
    private Tile currentTile;
    private boolean over = false;

    public GameEngine(List<Player> players, long seed) {
        this.state = new GameState(players);
        this.deck = new TileDeck(seed);
        this.currentTile = deck.draw();
    }

    public GameEngine(GameState state, TileDeck deck, Tile currentTile) {
        this.state = state;
        this.deck = deck;
        this.currentTile = currentTile;
    }

    public GameState state() { return state; }
    public Tile currentTile() { return currentTile; }
    public boolean isOver() { return over; }
    public List<Tile> deckRemaining() { return deck.remaining(); }
    public TileDeck deck() { return deck; }

    public List<GameEvent> drainEvents() {
        List<GameEvent> e = new ArrayList<>(events);
        events.clear();
        return e;
    }

    /**
     * Возвращает множество допустимых координат для текущего тайла.
     * @return множество позиций
     */
    public Set<Position> validPlacements() {
        return over || currentTile == null ? Set.of() : state.board().validPlacements(currentTile);
    }

    public boolean canPlaceMeeple(Position pos, int rotation, FeatureType type, Direction dir) {
        if (!state.hasMeepleAvailable(state.currentPlayer())) return false;
        Tile rotated = currentTile.rotate(rotation);
        if (type == FeatureType.MONASTERY) return rotated.hasMonastery();
        if (dir == null) return false;
        List<List<Direction>> segs = rotated.segments(type);
        int idx = -1;
        List<Direction> myDirs = null;
        for (int i = 0; i < segs.size(); i++) if (segs.get(i).contains(dir)) { idx = i; myDirs = segs.get(i); break; }
        if (myDirs == null) return false;
        UnionFind<SegmentKey> shadow = state.uf().copy();
        SegmentKey myKey = new SegmentKey(pos, type, idx);
        shadow.add(myKey);
        for (Direction d : myDirs) {
            SegmentKey other = state.segmentOf(pos.neighbor(d), d.opposite(), type);
            if (other != null) shadow.union(myKey, other);
        }
        SegmentKey root = shadow.find(myKey);
        return state.meeples().stream().noneMatch(m -> shadow.find(m.segment()).equals(root));
    }

    /**
     * Выполняет ход игрока (установка тайла и опционально мепла).
     * @param move объект хода
     * @throws IllegalArgumentException если ход недопустим
     */
    public void playMove(Move move) {
        if (over || currentTile == null) throw new IllegalStateException("Game is over");
        if (!state.board().isEmpty(move.position()))
            throw new IllegalArgumentException("Cell occupied");
        Tile rotated = currentTile.rotate(move.rotation());
        if (state.board().size() == 0 && !move.position().equals(new Position(0, 0)))
            throw new IllegalArgumentException("First tile must be at (0,0)");
        if (state.board().size() > 0 && !state.board().hasNeighbor(move.position()))
            throw new IllegalArgumentException("Tile must touch existing tile");
        if (!state.board().isEdgeCompatible(move.position(), rotated))
            throw new IllegalArgumentException("Incompatible edges");

        state.placeTile(move.position(), rotated);
        events.add(new GameEvent(EventType.TILE_PLACED,
                "Tile " + rotated.id() + " at " + move.position() + " rot=" + move.rotation()));

        if (move.meepleType() != null) placeMeeple(rotated, move);
        scoreCompleted(move.position(), rotated);
        advanceTurn();
    }

    /**
     * Пропускает текущий тайл, если его некуда поставить.
     */
    public void discardCurrentTile() {
        if (over) throw new IllegalStateException("Game is over");
        events.add(new GameEvent(EventType.TILE_DISCARDED, "Discarded tile " + (currentTile == null ? -1 : currentTile.id())));
        advanceTurn();
    }

    private void advanceTurn() {
        currentTile = deck.draw();
        state.nextTurn();
        if (currentTile == null) {
            finalScoring();
            over = true;
            events.add(new GameEvent(EventType.GAME_OVER, "Game over"));
        }
    }

    private void placeMeeple(Tile tile, Move move) {
        int player = state.currentPlayer();
        if (move.meepleType() == FeatureType.MONASTERY) {
            if (!tile.hasMonastery()) throw new IllegalArgumentException("No monastery on this tile");
            state.placeMonasteryMeeple(player, move.position());
        } else {
            if (move.meepleDirection() == null) throw new IllegalArgumentException("Direction required");
            SegmentKey seg = state.segmentOf(move.position(), move.meepleDirection(), move.meepleType());
            if (seg == null) throw new IllegalArgumentException("No such feature");
            state.placeMeeple(new Meeple(player, seg, move.meepleType()));
        }
        events.add(new GameEvent(EventType.MEEPLE_PLACED,
                "Player " + player + " placed meeple on " + move.meepleType()));
    }

    private void scoreCompleted(Position pos, Tile tile) {
        for (FeatureType type : new FeatureType[]{FeatureType.ROAD, FeatureType.CITY}) {
            List<List<Direction>> segs = tile.segments(type);
            for (int i = 0; i < segs.size(); i++) {
                SegmentKey key = new SegmentKey(pos, type, i);
                if (state.isFeatureComplete(key)) scoreFeature(key, type);
            }
        }
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++) {
                Position mp = new Position(pos.x() + dx, pos.y() + dy);
                Tile mt = state.board().get(mp);
                if (mt != null && mt.hasMonastery()) {
                    SegmentKey mon = new SegmentKey(mp, FeatureType.MONASTERY, 0);
                    if (state.board().isMonasteryComplete(mp)) scoreFeature(mon, FeatureType.MONASTERY);
                }
            }
    }

    private void scoreFeature(SegmentKey anySegment, FeatureType type) {
        List<Meeple> ms = state.meeplesOn(anySegment);
        if (ms.isEmpty()) return;
        int points = switch (type) {
            case ROAD -> state.uniquePositions(anySegment).size();
            case CITY -> state.uniquePositions(anySegment).size() * 2;
            case MONASTERY -> 9;
            case FIELD -> 0;
        };
        award(points, ms, type, EventType.FEATURE_SCORED);
        state.removeMeeples(anySegment);
    }

    private void award(int points, List<Meeple> ms, FeatureType type, EventType evType) {
        Map<Integer, Long> counts = ms.stream()
                .collect(Collectors.groupingBy(Meeple::playerIndex, Collectors.counting()));
        long max = counts.values().stream().mapToLong(Long::longValue).max().orElse(0);
        for (var e : counts.entrySet()) {
            if (e.getValue() == max) {
                state.players().get(e.getKey()).addScore(points);
                events.add(new GameEvent(evType,
                        "Player " + e.getKey() + " got " + points + " for " + type));
            }
        }
    }

    /**
     * Запускает финальный подсчет очков за незавершенные объекты и поля.
     */
    public void finalScoring() {
        Set<SegmentKey> seen = new HashSet<>();
        for (SegmentKey seg : new ArrayList<>(state.uf().components().keySet())) {
            SegmentKey root = state.uf().find(seg);
            if (!seen.add(root)) continue;
            if (seg.type() == FeatureType.FIELD) { scoreField(root); continue; }
            if (state.isFeatureComplete(seg)) continue;
            List<Meeple> ms = state.meeplesOn(root);
            if (ms.isEmpty()) continue;
            int points = switch (seg.type()) {
                case ROAD -> state.uniquePositions(root).size();
                case CITY -> state.uniquePositions(root).size();
                case MONASTERY -> 1 + countNeighbors(root);
                case FIELD -> 0;
            };
            award(points, ms, seg.type(), EventType.FINAL_SCORING);
            state.removeMeeples(root);
        }
    }

    private int countNeighbors(SegmentKey mon) {
        int c = 0;
        Position p = mon.position();
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 1; dy++)
                if (state.board().get(new Position(p.x() + dx, p.y() + dy)) != null) c++;
        return c;
    }

    private void scoreField(SegmentKey fieldRoot) {
        List<Meeple> ms = state.meeplesOn(fieldRoot);
        if (ms.isEmpty()) return;
        Set<SegmentKey> completedCities = new HashSet<>();
        for (SegmentKey seg : state.uf().components().getOrDefault(state.uf().find(fieldRoot), List.of())) {
            Position p = seg.position();
            Tile t = state.board().get(p);
            if (t == null) continue;
            for (Direction d : Direction.values()) {
                if (t.side(d) != TileSide.CITY) continue;
                SegmentKey city = state.segmentOf(p, d, FeatureType.CITY);
                if (city != null && state.isFeatureComplete(city)) completedCities.add(state.uf().find(city));
            }
        }
        int points = completedCities.size() * 3;
        if (points == 0) return;
        award(points, ms, FeatureType.FIELD, EventType.FINAL_SCORING);
        state.removeMeeples(fieldRoot);
    }
}