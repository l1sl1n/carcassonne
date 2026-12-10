package com.carcassonne.model;

public record Position(int x, int y) {
    public Position neighbor(Direction d) {
        return new Position(x + d.dx(), y + d.dy());
    }
}