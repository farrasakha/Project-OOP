package com.uiescape.frontend.projectiles;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Pool;

public class Projectile implements Pool.Poolable {

    private enum State {

        FLYING,
        PEELING,
        FINISHED
    }

    private State state = State.FINISHED;

    private ProjectileType type;

    private boolean enemyOwned;

    private float x;
    private float y;

    private float dirX;
    private float dirY;

    private float speed;
    private float maxDistance;

    private float distance;
    private float stateTime;

    private TextureRegion image;

    private Animation<TextureRegion> peelAnimation;

    private final Rectangle bounds =
        new Rectangle();

    // =========================
    // INITIALIZATION
    // =========================

    public void init(
        ProjectileType type,
        boolean enemyOwned,
        float x,
        float y,
        float dirX,
        float dirY,
        TextureRegion image,
        Animation<TextureRegion> peelAnimation
    ) {

        this.type = type;

        this.enemyOwned = enemyOwned;

        this.x = x;
        this.y = y;

        this.dirX = dirX;
        this.dirY = dirY;

        this.image = image;

        this.peelAnimation = peelAnimation;

        speed = type.getSpeed(enemyOwned);

        maxDistance = type.getRange(enemyOwned);

        distance = 0f;

        stateTime = 0f;

        state = State.FLYING;
    }

    // =========================
    // MOVEMENT
    // =========================

    public void advance(float delta) {

        if (!isFlying()) {
            return;
        }

        float movement = Math.min(
            speed * delta,
            Math.max(
                0f,
                maxDistance - distance
            )
        );

        x += dirX * movement;

        y += dirY * movement;

        distance += movement;
    }

    public boolean hasReachedRange() {

        return distance >= maxDistance - 0.001f;
    }

    // =========================
    // IMPACT
    // =========================

    public void impact(boolean playEffect) {

        if (!isFlying()) {
            return;
        }

        if (playEffect
            && type == ProjectileType.BANANA
            && peelAnimation != null) {

            state = State.PEELING;

            stateTime = 0f;

        } else {

            state = State.FINISHED;
        }
    }

    public void updateEffect(float delta) {

        if (state != State.PEELING) {
            return;
        }

        stateTime += delta;

        float duration =
            peelAnimation.getAnimationDuration()
                + 0.4f;

        if (stateTime >= duration) {

            state = State.FINISHED;
        }
    }

    // =========================
    // RENDER
    // =========================

    public void render(SpriteBatch batch) {

        if (isFinished()) {
            return;
        }

        TextureRegion frame;

        if (state == State.PEELING) {

            frame = peelAnimation.getKeyFrame(
                stateTime,
                false
            );

        } else {

            frame = image;
        }

        // Enemy projectiles use a different tint.

        if (enemyOwned) {

            batch.setColor(
                1f,
                0.55f,
                0.35f,
                1f
            );
        }

        batch.draw(
            frame,
            x,
            y,
            type.getWidth(),
            type.getHeight()
        );

        batch.setColor(
            1f,
            1f,
            1f,
            1f
        );
    }

    // =========================
    // COLLISION
    // =========================

    public Rectangle getBounds() {

        float inset =
            type == ProjectileType.BANANA
                ? 2f
                : 1.5f;

        return bounds.set(
            x + inset,
            y + inset,

            type.getWidth() - inset * 2f,

            type.getHeight() - inset * 2f
        );
    }

    // =========================
    // GETTERS
    // =========================

    public ProjectileType getType() {

        return type;
    }

    public boolean isEnemyOwned() {

        return enemyOwned;
    }

    public float getSpeed() {

        return speed;
    }

    public boolean isFlying() {

        return state == State.FLYING;
    }

    public boolean isFinished() {

        return state == State.FINISHED;
    }

    // =========================
    // OBJECT POOL RESET
    // =========================

    @Override
    public void reset() {

        type = null;

        x = 0f;
        y = 0f;

        dirX = 0f;
        dirY = 0f;

        speed = 0f;
        maxDistance = 0f;

        distance = 0f;
        stateTime = 0f;

        enemyOwned = false;

        image = null;
        peelAnimation = null;

        bounds.set(
            0f,
            0f,
            0f,
            0f
        );

        state = State.FINISHED;
    }
}
