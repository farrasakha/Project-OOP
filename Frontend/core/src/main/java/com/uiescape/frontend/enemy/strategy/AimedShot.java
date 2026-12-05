package com.uiescape.frontend.enemy.strategy;

import com.badlogic.gdx.math.Rectangle;

import com.uiescape.frontend.enemy.Enemy;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.projectiles.ProjectileSystem;
import com.uiescape.frontend.projectiles.ProjectileType;

public class AimedShot implements AttackStrategy {

    private static final float PREPARATION_TIME = 0.25f;

    private final ProjectileType type;

    private final float interval;
    private final float range;

    private float timer;
    private float preparationTimer;

    private boolean preparing;

    public AimedShot(
        ProjectileType type,
        float interval,
        float range
    ) {

        this.type = type;
        this.interval = interval;
        this.range = range;

        timer = interval;
    }

    @Override
    public void attack(
        Enemy enemy,
        Player player,
        PlayerStats stats,
        ProjectileSystem projectiles,
        float delta
    ) {

        if (stats.isDead()) {
            return;
        }

        Rectangle target = player.getBounds();

        float originX = enemy.getShotX();
        float originY = enemy.getShotY();

        float dx =
            target.x + target.width / 2f - originX;

        float dy =
            target.y + target.height / 2f - originY;

        float distanceSquared = dx * dx + dy * dy;

        // Face the player.
        if (dx != 0f) {
            enemy.setFacingRight(dx > 0f);
        }

        if (preparing) {

            preparationTimer -= delta;

            if (preparationTimer > 0f) {
                return;
            }

            preparing = false;
            timer = interval;

            if (distanceSquared == 0f
                || distanceSquared > range * range) {

                return;
            }

            projectiles.shoot(
                type,
                true,
                originX - type.getWidth() / 2f,
                originY - type.getHeight() / 2f,
                dx,
                dy
            );

            return;
        }

        timer = Math.max(
            0f,
            timer - delta
        );

        if (timer > 0f) {
            return;
        }

        if (distanceSquared > 0f
            && distanceSquared <= range * range) {

            preparing = true;

            preparationTimer = PREPARATION_TIME;
        }
    }

    @Override
    public void reset() {

        timer = interval;

        preparationTimer = 0f;

        preparing = false;
    }

    @Override
    public boolean isPreparing() {

        return preparing;
    }
}
