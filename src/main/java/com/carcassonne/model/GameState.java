package com.carcassonne.model;

import java.util.*;

/**
 * Состояние игры: игроки, доска, подданные и логика слияния фич.
 */
public class GameState {
    private final List<Player> players;
    private final Board board = new Board();
    private final UnionFind<SegmentKey> uf = new UnionFind<>();
    private final List<Meeple> meeples = new ArrayList<>();
    private int currentPlayer = 0;
    private int turn = 0;

    /**
     * Создает новое состояние игры с заданным списком игроков.
     * @param players список игроков
     */
    public GameState(List<Player> players) { this.players = players; }

    /**
     * Возвращает список игроков.
     * @return список игроков
     */
    public List<Player> players() { return players; }

    /**
     * Возвращает игровое поле.
     * @return доска
     */
    public Board board() { return board; }

    /**
     * Возвращает структуру Union-Find для фич.
     * @return DSU
     */
    public UnionFind<SegmentKey> uf() { return uf; }

    /**
     * Возвращает список установленных подданных.
     * @return список меплов
     */
    public List<Meeple> meeples() { return meeples; }

    /**
     * Возвращает индекс текущего игрока.
     * @return индекс игрока
     */
    public int currentPlayer() { return currentPlayer; }

    /**
     * Возвращает номер текущего хода.
     * @return номер хода
     */
    public int turn() { return turn; }

    /**
     * Передает ход следующему игроку.
     */
    public void nextTurn() { turn++; currentPlayer = (currentPlayer + 1) % players.size(); }

    /**
     * Находит сегмент фичи на конкретном тайле по направлению.
     * @param pos координаты тайла
     * @param dir направление стороны
     * @param type тип фичи
     * @return сегмент фичи или null
     */
    public SegmentKey segmentOf(Position pos, Direction dir, FeatureType type) {
        Tile t = board.get(pos);
        if (t == null) return null;
        List<List<Direction>> segs = t.segments(type);
        for (int i = 0; i < segs.size(); i++)
            if (segs.get(i).contains(dir)) return new SegmentKey(pos, type, i);
        return null;
    }

    /**
     * Устанавливает тайл на доску и объединяет его сегменты с соседними.
     * @param pos координаты
     * @param tile тайл
     */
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

    /**
     * Проверяет, занята ли уже фича подданным.
     * @param seg сегмент фичи
     * @return true, если занята
     */
    public boolean isFeatureOccupied(SegmentKey seg) {
        SegmentKey root = uf.find(seg);
        return meeples.stream().anyMatch(m -> uf.find(m.segment()).equals(root));
    }

    /**
     * Устанавливает подданного на фичу.
     * @param m подданный
     * @throws IllegalArgumentException если фича уже занята или нет свободных подданных
     */
    public void placeMeeple(Meeple m) {
        if (!hasMeepleAvailable(m.playerIndex())) throw new IllegalArgumentException("No meeples left");
        if (m.type() != FeatureType.MONASTERY && isFeatureOccupied(m.segment()))
            throw new IllegalArgumentException("Feature already occupied");
        meeples.add(m);
    }

    /**
     * Проверяет, есть ли у игрока свободные подданные.
     * @param playerIndex индекс игрока
     * @return true, если есть свободный
     */
    public boolean hasMeepleAvailable(int playerIndex) {
        long used = meeples.stream().filter(m -> m.playerIndex() == playerIndex).count();
        return used < 7;
    }

    /**
     * Проверяет, завершена ли фича (закрыта со всех сторон).
     * @param anySegment любой сегмент фичи
     * @return true, если завершена
     */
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

    /**
     * Возвращает множество уникальных координат, входящих в фичу.
     * @param anySegment любой сегмент фичи
     * @return множество позиций
     */
    public Set<Position> uniquePositions(SegmentKey anySegment) {
        SegmentKey root = uf.find(anySegment);
        Set<Position> out = new HashSet<>();
        for (SegmentKey seg : uf.components().getOrDefault(root, List.of()))
            out.add(seg.position());
        return out;
    }

    /**
     * Возвращает список подданных, стоящих на фиче.
     * @param anySegment любой сегмент фичи
     * @return список меплов
     */
    public List<Meeple> meeplesOn(SegmentKey anySegment) {
        SegmentKey root = uf.find(anySegment);
        return meeples.stream().filter(m -> uf.find(m.segment()).equals(root)).toList();
    }

    /**
     * Удаляет подданных с завершенной фичи.
     * @param anySegment любой сегмент фичи
     */
    public void removeMeeples(SegmentKey anySegment) {
        SegmentKey root = uf.find(anySegment);
        meeples.removeIf(m -> uf.find(m.segment()).equals(root));
    }

    /**
     * Устанавливает подданного на монастырь.
     * @param playerIndex индекс игрока
     * @param pos координаты монастыря
     */
    public void placeMonasteryMeeple(int playerIndex, Position pos) {
        SegmentKey key = new SegmentKey(pos, FeatureType.MONASTERY, 0);
        uf.add(key);
        placeMeeple(new Meeple(playerIndex, key, FeatureType.MONASTERY));
    }

    /**
     * Устанавливает текущего игрока (для загрузки).
     * @param p индекс игрока
     */
    public void setCurrentPlayer(int p) { currentPlayer = p; }

    /**
     * Устанавливает номер хода (для загрузки).
     * @param t номер хода
     */
    public void setTurn(int t) { turn = t; }
}