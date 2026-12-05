package com.uiescape.frontend.enemy;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.MathUtils;

import com.uiescape.frontend.enemy.strategy.VerticalPatrol;
import com.uiescape.frontend.enemy.strategy.StraightShot;

import com.uiescape.frontend.projectiles.ProjectileType;

public class Monkey extends Enemy {

    private static final float SPEED = 22f;

    private static final float STUN_DURATION = 4f;

    private static final float SHOOT_INTERVAL = 2f;

    private static final float SHOOT_RANGE = 110f;

    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> runAnimation;
    private final Animation<TextureRegion> hitAnimation;

    public Monkey(
        float x,
        float y,
        float minY,
        float maxY
    ) {

        super(
            x,

            MathUtils.clamp(
                y,
                Math.min(minY, maxY),
                Math.max(minY, maxY)
            ),

            new VerticalPatrol(
                minY,
                maxY,
                SPEED
            ),

            new StraightShot(
                ProjectileType.BANANA,
                SHOOT_INTERVAL,
                SHOOT_RANGE
            ),

            ProjectileType.BANANA,

            STUN_DURATION,

            // Hitbox.
            3f,
            1f,
            10f,
            15f
        );

        idleAnimation = loadSheet(
            "enemy/monkey/Idle.png",
            32,
            32,
            0.12f
        );

        runAnimation = loadSheet(
            "enemy/monkey/Run.png",
            32,
            32,
            0.10f
        );

        hitAnimation = loadSheet(
            "enemy/monkey/Hit.png",
            32,
            32,
            0.15f
        );
    }

    @Override
    public void render(SpriteBatch batch) {

        TextureRegion frame;

        float time = getAnimationTime();

        if (isStunned()) {

            if (time
                < hitAnimation.getAnimationDuration()) {

                frame = hitAnimation.getKeyFrame(
                    time,
                    false
                );

            } else {

                frame = idleAnimation.getKeyFrame(
                    time,
                    true
                );
            }

            batch.setColor(
                0.65f,
                0.8f,
                1f,
                1f
            );

        } else {

            frame = runAnimation.getKeyFrame(
                time,
                true
            );
        }

        drawFrame(
            batch,
            frame,
            getX() - 4f,
            getY() - 2f,
            24f,
            24f,
            false
        );

        batch.setColor(
            1f,
            1f,
            1f,
            1f
        );
    }
}
