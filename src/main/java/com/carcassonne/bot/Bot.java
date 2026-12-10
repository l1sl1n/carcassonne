package com.carcassonne.bot;

import com.carcassonne.engine.GameEngine;
import com.carcassonne.engine.Move;

public interface Bot {
    Move chooseMove(GameEngine engine);
}