package com.carcassonne;

import com.carcassonne.model.UnionFind;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UnionFindTest {
    @Test void unionAndFindWork() {
        UnionFind<String> uf = new UnionFind<>();
        uf.add("a"); uf.add("b"); uf.add("c");
        assertNotEquals(uf.find("a"), uf.find("b"));
        uf.union("a", "b");
        assertEquals(uf.find("a"), uf.find("b"));
        assertNotEquals(uf.find("a"), uf.find("c"));
    }

    @Test void pathCompressionKeepsRoot() {
        UnionFind<Integer> uf = new UnionFind<>();
        for (int i = 0; i < 100; i++) uf.add(i);
        for (int i = 1; i < 100; i++) uf.union(0, i);
        int root = uf.find(50);
        for (int i = 0; i < 100; i++) assertEquals(root, uf.find(i));
    }

    @Test void unionIsIdempotent() {
        UnionFind<String> uf = new UnionFind<>();
        uf.add("a"); uf.add("b");
        assertTrue(uf.union("a", "b"));
        assertFalse(uf.union("a", "b"));
    }

    @Test void copyIsIndependent() {
        UnionFind<String> uf = new UnionFind<>();
        uf.add("a"); uf.add("b");
        uf.union("a", "b");
        UnionFind<String> copy = uf.copy();
        copy.add("c");
        assertTrue(uf.find("a").equals(uf.find("b")));
        assertTrue(copy.find("a").equals(copy.find("b")));
        assertNotEquals(uf.find("a"), copy.find("c"));
    }
}