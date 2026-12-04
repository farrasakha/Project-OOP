package com.uiescape.frontend.enemy.strategy;

import com.badlogic.gdx.math.MathUtils;

import com.uiescape.frontend.enemy.Enemy;
import com.uiescape.frontend.level.Level;

public class VerticalPatrol implements MovementStrategy {

    private final float minY;
    private final float maxY;
    private final float speed;

    private int direction = 1;

    public VerticalPatrol(
        float minY,
        float maxY,
        float speed
    ) {

        this.minY = Math.min(minY, maxY);
        this.maxY = Math.max(minY, maxY);
        this.speed = speed;
    }

    @Override
    public void move(
        Enemy enemy,
        Level level,
        float delta
    ) {

        float nextY = enemy.getY()
            + speed * direction * delta;

        nextY = MathUtils.clamp(
            nextY,
            minY,
            maxY
        );

        // Preserve original Level 1 patrol behavior.
        // Check obstacles for Level 2.

        boolean checkObstacle =
            level.isLevelTwo();

        boolean moved = enemy.moveTo(
            enemy.getX(),
            nextY,
            level,
            checkObstacle
        );

        if (!moved) {

            direction *= -1;

        } else if (nextY >= maxY) {

            direction = -1;

        } else if (nextY <= minY) {

            direction = 1;
        }
    }
}
