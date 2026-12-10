package com.carcassonne.model;

public class Player {
    private final String name;
    private int score;
    public Player(String name) { this.name = name; }
    public String name() { return name; }
    public int score() { return score; }
    public void addScore(int s) { score += s; }
    public void setScore(int s) { score = s; }
}