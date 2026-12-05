package com.uiescape.frontend.enemy;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.uiescape.frontend.enemy.strategy.Stationary;
import com.uiescape.frontend.enemy.strategy.AimedShot;

import com.uiescape.frontend.projectiles.ProjectileType;

public class Squirrel extends Enemy {

    private static final float STUN_DURATION = 4f;

    private static final float SHOOT_INTERVAL = 2.5f;

    private static final float SHOOT_RANGE = 140f;

    // Consistent crop for all animation frames.

    private static final int CROP_X = 20;
    private static final int CROP_Y = 12;

    private static final int CROP_WIDTH = 40;
    private static final int CROP_HEIGHT = 36;

    private final Animation<TextureRegion> idleAnimation;
    private final Animation<TextureRegion> crouchAnimation;
    private final Animation<TextureRegion> hurtAnimation;

    public Squirrel(
        float x,
        float y
    ) {

        super(
            x,
            y,

            new Stationary(),

            new AimedShot(
                ProjectileType.ACORN,
                SHOOT_INTERVAL,
                SHOOT_RANGE
            ),

            ProjectileType.ACORN,

            STUN_DURATION,

            // Hitbox.
            3f,
            1f,
            10f,
            14f
        );

        idleAnimation = loadFrames(
            "enemy/squirrel/idle/player-idle-",
            8,
            0.12f,
            CROP_X,
            CROP_Y,
            CROP_WIDTH,
            CROP_HEIGHT
        );

        crouchAnimation = loadFrames(
            "enemy/squirrel/crouch/player-crouch-",
            2,
            0.12f,
            CROP_X,
            CROP_Y,
            CROP_WIDTH,
            CROP_HEIGHT
        );

        hurtAnimation = loadFrames(
            "enemy/squirrel/hurt/player-hurt-",
            2,
            0.15f,
            CROP_X,
            CROP_Y,
            CROP_WIDTH,
            CROP_HEIGHT
        );
    }

    @Override
    public float getShotY() {

        return getY() + 8f;
    }

    @Override
    public void render(SpriteBatch batch) {

        TextureRegion frame;

        float time = getAnimationTime();

        if (isStunned()) {

            frame = hurtAnimation.getKeyFrame(
                time,
                true
            );

            batch.setColor(
                0.65f,
                0.8f,
                1f,
                1f
            );

        } else if (isPreparingAttack()) {

            frame = crouchAnimation.getKeyFrame(
                time,
                false
            );

        } else {

            frame = idleAnimation.getKeyFrame(
                time,
                true
            );
        }

        drawFrame(
            batch,
            frame,
            getX() - 4f,
            getY(),
            24f,
            21.6f,
            !isFacingRight()
        );

        batch.setColor(
            1f,
            1f,
            1f,
            1f
        );
    }
}
