package com.uiescape.frontend.player;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class Player {

    // =========================
    // PLAYER ASSETS
    // =========================

    private final Texture spriteSheet;

    private final Animation<TextureRegion> walkDown;
    private final Animation<TextureRegion> walkUp;
    private final Animation<TextureRegion> walkLeft;
    private final Animation<TextureRegion> walkRight;

    private Animation<TextureRegion> currentAnimation;
    private TextureRegion currentFrame;

    // =========================
    // DAMAGE FEEDBACK
    // =========================

    private static final float BLINK_INTERVAL = 0.1f;

    private float blinkTime = 0f;

    private boolean visible = true;

    // =========================
    // COLLISION
    // =========================

    private Array<Polygon> collisions =
        new Array<>();

    private final Rectangle bounds =
        new Rectangle();

    private final Polygon footPolygon =
        new Polygon(
            new float[] {
                3, 1,
                9, 1,
                9, 6,
                3, 6
            }
        );

    // =========================
    // PLAYER PROPERTIES
    // =========================

    private float x;
    private float y;

    private float stateTime;

    private final float speed = 80f;

    private final float width = 12f;
    private final float height = 20f;

    private float worldWidth = 320f;
    private float worldHeight = 240f;

    private float facingX = 0f;
    private float facingY = 1f;

    // =========================
    // CONSTRUCTOR
    // =========================

    public Player(float x, float y) {

        this.x = x;
        this.y = y;

        spriteSheet =
            new Texture("player/SpriteSheet.png");

        spriteSheet.setFilter(

            Texture.TextureFilter.Nearest,

            Texture.TextureFilter.Nearest
        );

        TextureRegion[][] frames =
            TextureRegion.split(
                spriteSheet,
                23,
                36
            );

        walkDown =
            createAnimation(frames[0]);

        walkRight =
            createAnimation(frames[2]);

        walkUp =
            createAnimation(frames[3]);

        walkLeft =
            createAnimation(frames[6]);

        currentAnimation = walkUp;

        currentFrame =
            walkUp.getKeyFrame(0);
    }

    private Animation<TextureRegion> createAnimation(
        TextureRegion[] frames
    ) {

        return new Animation<>(
            0.12f,
            frames
        );
    }

    // =========================
    // WORLD CONFIGURATION
    // =========================

    public void setWorldSize(
        float width,
        float height
    ) {

        worldWidth = width;
        worldHeight = height;
    }

    public void setCollisions(
        Array<Polygon> collisions
    ) {

        this.collisions = collisions;
    }

    // =========================
    // COLLISION SYSTEM
    // =========================

    private boolean canMove(
        float nextX,
        float nextY
    ) {

        if (nextX < 0
            || nextY < 0
            || nextX + width > worldWidth
            || nextY + height > worldHeight) {

            return false;
        }

        footPolygon.setPosition(
            nextX,
            nextY
        );

        for (Polygon obstacle : collisions) {

            if (Intersector.overlapConvexPolygons(
                footPolygon,
                obstacle
            )) {

                return false;
            }
        }

        return true;
    }

    // =========================
    // MOVEMENT RECEIVER
    // =========================

    public void move(
        float directionX,
        float directionY,
        float delta
    ) {

        float dx = 0f;
        float dy = 0f;

        float previousX = x;
        float previousY = y;

        if (directionY > 0f) {

            dy = 1f;

            facingX = 0f;
            facingY = 1f;

            currentAnimation = walkUp;

        } else if (directionY < 0f) {

            dy = -1f;

            facingX = 0f;
            facingY = -1f;

            currentAnimation = walkDown;

        } else if (directionX < 0f) {

            dx = -1f;

            facingX = -1f;
            facingY = 0f;

            currentAnimation = walkLeft;

        } else if (directionX > 0f) {

            dx = 1f;

            facingX = 1f;
            facingY = 0f;

            currentAnimation = walkRight;
        }

        dx *= speed * delta;
        dy *= speed * delta;

        if (canMove(x + dx, y)) {

            x += dx;
        }

        if (canMove(x, y + dy)) {

            y += dy;
        }

        // Animation only advances when
        // the player actually moves.

        boolean moving =

            Math.abs(x - previousX) > 0.0001f

                || Math.abs(y - previousY) > 0.0001f;

        if (moving) {

            stateTime += delta;

            currentFrame =
                currentAnimation.getKeyFrame(
                    stateTime,
                    true
                );

        } else {

            stateTime = 0f;

            currentFrame =
                currentAnimation.getKeyFrame(0);
        }
    }

    // =========================
    // DAMAGE EFFECT
    // =========================

    public void updateDamageEffect(
        float delta,
        PlayerStats stats
    ) {

        if (stats.isInvulnerable()) {

            blinkTime += delta;

            visible =
                ((int) (blinkTime / BLINK_INTERVAL))
                    % 2 == 0;

        } else {

            blinkTime = 0f;

            visible = true;
        }
    }

    // =========================
    // RENDER
    // =========================

    public void render(SpriteBatch batch) {

        if (visible) {

            batch.draw(
                currentFrame,
                x,
                y,
                width,
                height
            );
        }
    }

    // =========================
    // HITBOX
    // =========================

    public Rectangle getBounds() {

        return bounds.set(
            x + 3,
            y + 1,
            6,
            5
        );
    }

    // =========================
    // PROJECTILE DIRECTION
    // =========================

    public float getFacingX() {

        return facingX;
    }

    public float getFacingY() {

        return facingY;
    }

    public float getShootX() {

        return x
            + width / 2f
            - 5f
            + facingX * 10f;
    }

    public float getShootY() {

        return y
            + 4f
            + facingY * 10f;
    }

    // =========================
    // POSITION AND DIMENSIONS
    // =========================

    public float getX() {

        return x;
    }

    public float getY() {

        return y;
    }

    public float getCenterX() {

        return x + width / 2f;
    }

    public float getCenterY() {

        return y + height / 2f;
    }

    public float getWidth() {

        return width;
    }

    public float getHeight() {

        return height;
    }

    public void setPosition(
        float x,
        float y
    ) {

        this.x = x;
        this.y = y;

        stateTime = 0f;

        currentFrame =
            currentAnimation.getKeyFrame(0);
    }

    // =========================
    // CLEANUP
    // =========================

    public void dispose() {

        spriteSheet.dispose();
    }
}
