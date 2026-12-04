package com.uiescape.frontend.enemy.strategy;

import com.uiescape.frontend.enemy.Enemy;
import com.uiescape.frontend.level.Level;

public interface MovementStrategy {

    void move(
        Enemy enemy,
        Level level,
        float delta
    );
}
