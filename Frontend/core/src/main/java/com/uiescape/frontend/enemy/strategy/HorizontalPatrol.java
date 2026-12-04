package com.uiescape.frontend.enemy.strategy;

import com.badlogic.gdx.math.MathUtils;

import com.uiescape.frontend.enemy.Enemy;
import com.uiescape.frontend.level.Level;

public class HorizontalPatrol implements MovementStrategy {

    private final float minX;
    private final float maxX;
    private final float speed;

    private int direction = 1;

    public HorizontalPatrol(
        float minX,
        float maxX,
        float speed
    ) {

        this.minX = Math.min(minX, maxX);
        this.maxX = Math.max(minX, maxX);
        this.speed = speed;
    }

    @Override
    public void move(
        Enemy enemy,
        Level level,
        float delta
    ) {

        float nextX = enemy.getX()
            + speed * direction * delta;

        nextX = MathUtils.clamp(
            nextX,
            minX,
            maxX
        );

        boolean moved = enemy.moveTo(
            nextX,
            enemy.getY(),
            level,
            true
        );

        if (!moved) {

            direction *= -1;

        } else if (nextX >= maxX) {

            direction = -1;

        } else if (nextX <= minX) {

            direction = 1;
        }
    }
}
