package com.carcassonne.model;

import java.util.*;

/**
 * Обобщенная структура «Объединение непересекающихся множеств» (DSU).
 * Использует объединение по рангу и сжатие путей.
 */
public class UnionFind<T> {
    private final Map<T, T> parent = new HashMap<>();
    private final Map<T, Integer> rank = new HashMap<>();

    /**
     * Добавляет элемент в структуру (создает новое множество).
     * @param e элемент
     */
    public void add(T e) {
        parent.putIfAbsent(e, e);
        rank.putIfAbsent(e, 0);
    }

    /**
     * Находит корень множества с применением сжатия путей.
     * @param e элемент
     * @return корень множества
     */
    public T find(T e) {
        if (!parent.containsKey(e)) { add(e); return e; }
        T p = parent.get(e);
        if (p.equals(e)) return e;
        T root = find(p);
        parent.put(e, root);
        return root;
    }

    /**
     * Объединяет два множества по рангу.
     * @return true, если объединение произошло
     */
    public boolean union(T a, T b) {
        T ra = find(a), rb = find(b);
        if (ra.equals(rb)) return false;
        int ka = rank.get(ra), kb = rank.get(rb);
        if (ka < kb) parent.put(ra, rb);
        else if (ka > kb) parent.put(rb, ra);
        else { parent.put(rb, ra); rank.put(ra, ka + 1); }
        return true;
    }

    public Map<T, List<T>> components() {
        Map<T, List<T>> res = new HashMap<>();
        for (T e : parent.keySet())
            res.computeIfAbsent(find(e), k -> new ArrayList<>()).add(e);
        return res;
    }

    public UnionFind<T> copy() {
        UnionFind<T> uf = new UnionFind<>();
        uf.parent.putAll(this.parent);
        uf.rank.putAll(this.rank);
        return uf;
    }
}