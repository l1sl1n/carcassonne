package com.carcassonne.model;

public record Meeple(int playerIndex, SegmentKey segment, FeatureType type) {}