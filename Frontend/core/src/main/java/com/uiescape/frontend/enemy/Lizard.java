package com.uiescape.frontend.enemy;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.MathUtils;

import com.uiescape.frontend.enemy.strategy.HorizontalPatrol;
import com.uiescape.frontend.enemy.strategy.ContactDamage;

public class Lizard extends Enemy {

    private static final float SPEED = 30f;

    private final Animation<TextureRegion> idleAnimation;

    private final Animation<TextureRegion> walkLeftAnimation;

    private final Animation<TextureRegion> walkRightAnimation;

    // Original constructor: retained for Level 2.

    public Lizard(
        float x,
        float y,
        float minX,
        float maxX
    ) {

        this(
            x,
            y,
            minX,
            maxX,
            1
        );
    }

    // New constructor for Level 3.

    public Lizard(
        float x,
        float y,
        float minX,
        float maxX,
        int startDirection
    ) {

        super(
            MathUtils.clamp(
                x,
                Math.min(minX, maxX),
                Math.max(minX, maxX)
            ),

            y,

            new HorizontalPatrol(
                minX,
                maxX,
                SPEED,
                startDirection
            ),

            new ContactDamage(1),

            // No projectile weakness.
            null,

            // Cannot be stunned.
            0f,

            // Hitbox.
            2f,
            1f,
            18f,
            9f
        );

        setFacingRight(startDirection >= 0);

        idleAnimation = loadSheet(
            "enemy/lizard/idle_sheet.png",
            48,
            48,
            0.15f
        );

        walkLeftAnimation = loadSheet(
            "enemy/lizard/walk_left_sheet.png",
            48,
            48,
            0.10f
        );

        walkRightAnimation = loadSheet(
            "enemy/lizard/walk_right_sheet.png",
            48,
            48,
            0.10f
        );
    }

    @Override
    public void render(SpriteBatch batch) {

        Animation<TextureRegion> animation;

        if (!isMoving()) {

            animation = idleAnimation;

        } else if (isFacingRight()) {

            animation = walkRightAnimation;

        } else {

            animation = walkLeftAnimation;
        }

        TextureRegion frame = animation.getKeyFrame(
            getAnimationTime(),
            true
        );

        drawFrame(
            batch,
            frame,
            getX() - 6f,
            getY() - 4f,
            32f,
            32f,
            false
        );
    }
}
