package com.carcassonne.engine;

public record GameEvent(EventType type, String message) {}