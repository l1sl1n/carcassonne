package com.carcassonne.model;

import java.util.*;

public class GameState {
    private final List<Player> players;
    private final Board board = new Board();
    private final UnionFind<SegmentKey> uf = new UnionFind<>();
    private final List<Meeple> meeples = new ArrayList<>();
    private int currentPlayer = 0;
    private int turn = 0;

    public GameState(List<Player> players) { this.players = players; }

    public List<Player> players() { return players; }
    public Board board() { return board; }
    public UnionFind<SegmentKey> uf() { return uf; }
    public List<Meeple> meeples() { return meeples; }
    public int currentPlayer() { return currentPlayer; }
    public int turn() { return turn; }
    public void nextTurn() { turn++; currentPlayer = (currentPlayer + 1) % players.size(); }

    public SegmentKey segmentOf(Position pos, Direction dir, FeatureType type) {
        Tile t = board.get(pos);
        if (t == null) return null;
        List<List<Direction>> segs = t.segments(type);
        for (int i = 0; i < segs.size(); i++)
            if (segs.get(i).contains(dir)) return new SegmentKey(pos, type, i);
        return null;
    }

    public void placeTile(Position pos, Tile tile) {
        board.place(pos, tile);
        for (FeatureType type : new FeatureType[]{FeatureType.ROAD, FeatureType.CITY, FeatureType.FIELD}) {
            List<List<Direction>> segs = tile.segments(type);
            for (int i = 0; i < segs.size(); i++) {
                SegmentKey key = new SegmentKey(pos, type, i);
                uf.add(key);
                for (Direction d : segs.get(i)) {
                    SegmentKey other = segmentOf(pos.neighbor(d), d.opposite(), type);
                    if (other != null) uf.union(key, other);
                }
            }
        }
        if (tile.hasMonastery()) uf.add(new SegmentKey(pos, FeatureType.MONASTERY, 0));
    }

    public boolean isFeatureOccupied(SegmentKey seg) {
        SegmentKey root = uf.find(seg);
        return meeples.stream().anyMatch(m -> uf.find(m.segment()).equals(root));
    }

    public void placeMeeple(Meeple m) {
        if (!hasMeepleAvailable(m.playerIndex())) throw new IllegalArgumentException("No meeples left");
        if (m.type() != FeatureType.MONASTERY && isFeatureOccupied(m.segment()))
            throw new IllegalArgumentException("Feature already occupied");
        meeples.add(m);
    }

    public boolean hasMeepleAvailable(int playerIndex) {
        long used = meeples.stream().filter(m -> m.playerIndex() == playerIndex).count();
        return used < 7;
    }

    public boolean isFeatureComplete(SegmentKey anySegment) {
        if (anySegment.type() == FeatureType.MONASTERY)
            return board.isMonasteryComplete(anySegment.position());
        SegmentKey root = uf.find(anySegment);
        List<SegmentKey> members = uf.components().getOrDefault(root, List.of());
        if (members.isEmpty()) return false;
        for (SegmentKey seg : members) {
            Tile t = board.get(seg.position());
            if (t == null) return false;
            List<List<Direction>> segs = t.segments(seg.type());
            if (seg.index() >= segs.size()) return false;
            List<Direction> dirs = segs.get(seg.index());
            for (Direction d : dirs) {
                Position np = seg.position().neighbor(d);
                if (board.isEmpty(np)) return false;
                Tile n = board.get(np);
                if (n.side(d.opposite()) != t.side(d)) return false;
            }
        }
        return true;
    }

    public Set<Position> uniquePositions(SegmentKey anySegment) {
        SegmentKey root = uf.find(anySegment);
        Set<Position> out = new HashSet<>();
        for (SegmentKey seg : uf.components().getOrDefault(root, List.of()))
            out.add(seg.position());
        return out;
    }

    public List<Meeple> meeplesOn(SegmentKey anySegment) {
        SegmentKey root = uf.find(anySegment);
        return meeples.stream().filter(m -> uf.find(m.segment()).equals(root)).toList();
    }

    public void removeMeeples(SegmentKey anySegment) {
        SegmentKey root = uf.find(anySegment);
        meeples.removeIf(m -> uf.find(m.segment()).equals(root));
    }

    public void placeMonasteryMeeple(int playerIndex, Position pos) {
        SegmentKey key = new SegmentKey(pos, FeatureType.MONASTERY, 0);
        uf.add(key);
        placeMeeple(new Meeple(playerIndex, key, FeatureType.MONASTERY));
    }

    public void setCurrentPlayer(int p) { currentPlayer = p; }
    public void setTurn(int t) { turn = t; }
}