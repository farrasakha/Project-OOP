package com.uiescape.frontend.enemy;

import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import com.uiescape.frontend.enemy.strategy.MovementStrategy;
import com.uiescape.frontend.enemy.strategy.AttackStrategy;

import com.uiescape.frontend.level.Level;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.projectiles.ProjectileType;
import com.uiescape.frontend.projectiles.ProjectileSystem;

public abstract class Enemy {

    private float x;
    private float y;

    private final MovementStrategy movementStrategy;
    private final AttackStrategy attackStrategy;

    private final ProjectileType weakness;

    private final float stunDuration;

    private float stunTime;
    private float animationTime;

    private boolean facingRight = true;
    private boolean moving;

    private final float hitboxOffsetX;
    private final float hitboxOffsetY;
    private final float hitboxWidth;
    private final float hitboxHeight;

    private final Rectangle bounds = new Rectangle();

    private final Rectangle movementBounds =
        new Rectangle();

    private final Array<Texture> textures =
        new Array<>();

    protected Enemy(
        float x,
        float y,
        MovementStrategy movementStrategy,
        AttackStrategy attackStrategy,
        ProjectileType weakness,
        float stunDuration,
        float hitboxOffsetX,
        float hitboxOffsetY,
        float hitboxWidth,
        float hitboxHeight
    ) {

        this.x = x;
        this.y = y;

        this.movementStrategy = movementStrategy;
        this.attackStrategy = attackStrategy;

        this.weakness = weakness;
        this.stunDuration = stunDuration;

        this.hitboxOffsetX = hitboxOffsetX;
        this.hitboxOffsetY = hitboxOffsetY;

        this.hitboxWidth = hitboxWidth;
        this.hitboxHeight = hitboxHeight;
    }

    // =========================
    // MOVEMENT UPDATE
    // =========================

    public final void update(
        float delta,
        Level level
    ) {

        animationTime += delta;

        moving = false;

        if (isStunned()) {

            stunTime = Math.max(
                0f,
                stunTime - delta
            );

            return;
        }

        movementStrategy.move(
            this,
            level,
            delta
        );
    }

    // =========================
    // ATTACK
    // =========================

    public final void attack(
        Player player,
        PlayerStats stats,
        ProjectileSystem projectiles,
        float delta
    ) {

        if (isStunned() || stats.isDead()) {
            return;
        }

        boolean wasPreparing =
            attackStrategy.isPreparing();

        attackStrategy.attack(
            this,
            player,
            stats,
            projectiles,
            delta
        );

        if (!wasPreparing
            && attackStrategy.isPreparing()) {

            animationTime = 0f;
        }
    }

    // =========================
    // COLLISION MOVEMENT
    // =========================

    public final boolean moveTo(
        float nextX,
        float nextY,
        Level level,
        boolean checkObstacle
    ) {

        movementBounds.set(
            nextX + hitboxOffsetX,
            nextY + hitboxOffsetY,
            hitboxWidth,
            hitboxHeight
        );

        if (movementBounds.x < 0f
            || movementBounds.y < 0f
            || movementBounds.x
            + movementBounds.width
            > level.getWorldWidth()
            || movementBounds.y
            + movementBounds.height
            > level.getWorldHeight()) {

            return false;
        }

        if (checkObstacle
            && level.hitsObstacle(movementBounds)) {

            return false;
        }

        float dx = nextX - x;
        float dy = nextY - y;

        if (dx != 0f) {

            facingRight = dx > 0f;
        }

        moving = dx != 0f || dy != 0f;

        x = nextX;
        y = nextY;

        return true;
    }

    // =========================
    // HIT AND STUN
    // =========================

    public final boolean onProjectileHit(
        ProjectileType type
    ) {

        // Wrong weapon or immune enemy.
        if (weakness == null || weakness != type) {

            return false;
        }

        stunTime = stunDuration;

        animationTime = 0f;

        moving = false;

        attackStrategy.reset();

        return true;
    }

    public final boolean isStunned() {

        return stunTime > 0f;
    }

    public final boolean isPreparingAttack() {

        return attackStrategy.isPreparing();
    }

    // =========================
    // ANIMATION RESOURCES
    // =========================

    protected final Texture loadTexture(String path) {

        Texture texture = new Texture(path);

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        textures.add(texture);

        return texture;
    }

    protected final Animation<TextureRegion> loadSheet(
        String path,
        int frameWidth,
        int frameHeight,
        float frameDuration
    ) {

        Texture texture = loadTexture(path);

        TextureRegion[][] frames =
            TextureRegion.split(
                texture,
                frameWidth,
                frameHeight
            );

        return new Animation<>(
            frameDuration,
            frames[0]
        );
    }

    protected final Animation<TextureRegion> loadFrames(
        String prefix,
        int frameCount,
        float frameDuration,
        int cropX,
        int cropY,
        int cropWidth,
        int cropHeight
    ) {

        TextureRegion[] frames =
            new TextureRegion[frameCount];

        for (int i = 0; i < frameCount; i++) {

            Texture texture = loadTexture(
                prefix + (i + 1) + ".png"
            );

            frames[i] = new TextureRegion(
                texture,
                cropX,
                cropY,
                cropWidth,
                cropHeight
            );
        }

        return new Animation<>(
            frameDuration,
            frames
        );
    }

    // =========================
    // RENDER
    // =========================

    public abstract void render(SpriteBatch batch);

    protected final void drawFrame(
        SpriteBatch batch,
        TextureRegion frame,
        float drawX,
        float drawY,
        float width,
        float height,
        boolean flipX
    ) {

        if (flipX) {

            batch.draw(
                frame,
                drawX + width,
                drawY,
                -width,
                height
            );

        } else {

            batch.draw(
                frame,
                drawX,
                drawY,
                width,
                height
            );
        }
    }

    // =========================
    // GETTERS
    // =========================

    public final Rectangle getBounds() {

        return bounds.set(
            x + hitboxOffsetX,
            y + hitboxOffsetY,
            hitboxWidth,
            hitboxHeight
        );
    }

    public float getShotX() {
        return x + 8f;
    }

    public float getShotY() {
        return y + 6f;
    }

    public final float getX() {
        return x;
    }

    public final float getY() {
        return y;
    }

    public final boolean isMoving() {
        return moving;
    }

    public final boolean isFacingRight() {
        return facingRight;
    }

    public final void setFacingRight(boolean facingRight) {

        this.facingRight = facingRight;
    }

    protected final float getAnimationTime() {

        return animationTime;
    }

    // =========================
    // CLEANUP
    // =========================

    public final void dispose() {

        for (Texture texture : textures) {

            texture.dispose();
        }

        textures.clear();
    }
}
