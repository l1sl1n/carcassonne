// Копирование для теневой проверки
package com.carcassonne.model;

import java.util.*;

public class UnionFind<T> {
    private final Map<T, T> parent = new HashMap<>();
    private final Map<T, Integer> rank = new HashMap<>();

    public void add(T e) {
        parent.putIfAbsent(e, e);
        rank.putIfAbsent(e, 0);
    }

    public T find(T e) {
        if (!parent.containsKey(e)) { add(e); return e; }
        T p = parent.get(e);
        if (p.equals(e)) return e;
        T root = find(p);
        parent.put(e, root);
        return root;
    }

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