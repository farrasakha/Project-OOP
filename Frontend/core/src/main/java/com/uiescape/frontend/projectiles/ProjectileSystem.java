package com.uiescape.frontend.projectiles;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.Rectangle;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;

import com.uiescape.frontend.enemy.Enemy;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.level.Level;

public class ProjectileSystem {

    private static final int MAX_ACTIVE = 128;

    private static final float MAX_STEP_DISTANCE = 2f;

    private final TextureRegion bananaImage;
    private final TextureRegion acornImage;

    private final Animation<TextureRegion> peelAnimation;

    private final Array<Projectile> active =
        new Array<>();

    private final Pool<Projectile> pool =
        new Pool<Projectile>(16, MAX_ACTIVE) {

            @Override
            protected Projectile newObject() {

                return new Projectile();
            }
        };

    public ProjectileSystem(
        TextureRegion bananaImage,
        TextureRegion acornImage,
        Animation<TextureRegion> peelAnimation
    ) {

        this.bananaImage = bananaImage;

        this.acornImage = acornImage;

        this.peelAnimation = peelAnimation;
    }

    // =========================
    // CREATE PROJECTILE
    // =========================

    public boolean shoot(
        ProjectileType type,
        boolean enemyOwned,
        float x,
        float y,
        float dx,
        float dy
    ) {

        if (type == null
            || active.size >= MAX_ACTIVE) {

            return false;
        }

        float length = (float) Math.sqrt(
            dx * dx + dy * dy
        );

        if (length == 0f
            || !Float.isFinite(length)) {

            return false;
        }

        TextureRegion image =
            type == ProjectileType.BANANA
                ? bananaImage
                : acornImage;

        // Acorn is unavailable in Level 1.

        if (image == null) {

            return false;
        }

        // OBJECT POOL: obtain reusable object.

        Projectile projectile = pool.obtain();

        projectile.init(
            type,
            enemyOwned,

            x,
            y,

            dx / length,
            dy / length,

            image,
            peelAnimation
        );

        active.add(projectile);

        return true;
    }

    // Compatibility for existing banana-only callers.

    public boolean shoot(
        boolean enemyOwned,
        float x,
        float y,
        float dx,
        float dy
    ) {

        return shoot(
            ProjectileType.BANANA,
            enemyOwned,
            x,
            y,
            dx,
            dy
        );
    }

    // =========================
    // UPDATE
    // =========================

    public void update(
        float delta,
        Player player,
        PlayerStats stats,
        Array<Enemy> enemies,
        Level level
    ) {

        for (int i = active.size - 1; i >= 0; i--) {

            Projectile projectile = active.get(i);

            if (projectile.isFlying()) {

                updateFlying(
                    projectile,
                    delta,
                    player,
                    stats,
                    enemies,
                    level
                );

            } else {

                projectile.updateEffect(delta);
            }

            if (projectile.isFinished()) {

                active.removeIndex(i);

                // OBJECT POOL: release object.

                pool.free(projectile);
            }

            if (stats.isDead()) {
                break;
            }
        }
    }

    private void updateFlying(
        Projectile projectile,
        float delta,
        Player player,
        PlayerStats stats,
        Array<Enemy> enemies,
        Level level
    ) {

        // Check the initial position before moving.

        if (checkCollision(
            projectile,
            player,
            stats,
            enemies,
            level
        )) {

            return;
        }

        float remaining = delta;

        // Small movement steps reduce tunneling
        // through narrow obstacles and hitboxes.

        while (remaining > 0f
            && projectile.isFlying()) {

            float step = Math.min(
                remaining,

                MAX_STEP_DISTANCE
                    / projectile.getSpeed()
            );

            projectile.advance(step);

            remaining -= step;

            if (checkCollision(
                projectile,
                player,
                stats,
                enemies,
                level
            )) {

                break;
            }

            if (projectile.hasReachedRange()) {

                projectile.impact(true);

                break;
            }
        }
    }

    // =========================
    // COLLISION
    // =========================

    private boolean checkCollision(
        Projectile projectile,
        Player player,
        PlayerStats stats,
        Array<Enemy> enemies,
        Level level
    ) {

        Rectangle bounds =
            projectile.getBounds();

        boolean outsideMap =

            bounds.x < 0f

                || bounds.y < 0f

                || bounds.x + bounds.width
                > level.getWorldWidth()

                || bounds.y + bounds.height
                > level.getWorldHeight();

        if (outsideMap) {

            projectile.impact(false);

            return true;
        }

        // Environment collision.

        if (level.hitsObstacle(bounds)) {

            projectile.impact(true);

            return true;
        }

        // Enemy projectile hits player.

        if (projectile.isEnemyOwned()) {

            if (bounds.overlaps(
                player.getBounds()
            )) {

                stats.takeDamage(1);

                projectile.impact(true);

                return true;
            }

            return false;
        }

        // Player projectile hits enemy.

        for (int i = 0; i < enemies.size; i++) {

            Enemy enemy = enemies.get(i);

            if (!bounds.overlaps(
                enemy.getBounds()
            )) {

                continue;
            }

            boolean affected =
                enemy.onProjectileHit(
                    projectile.getType()
                );

            // Correct weapon:
            // apply stun and impact animation.
            //
            // Wrong weapon:
            // projectile disappears immediately.

            projectile.impact(affected);

            return true;
        }

        return false;
    }

    // =========================
    // RENDER
    // =========================

    public void render(SpriteBatch batch) {

        for (Projectile projectile : active) {

            projectile.render(batch);
        }
    }

    // =========================
    // DEBUG INFORMATION
    // =========================

    public int getActiveCount() {

        return active.size;
    }

    public int getFreeCount() {

        return pool.getFree();
    }

    // =========================
    // CLEANUP
    // =========================

    public void clear() {

        for (Projectile projectile : active) {

            pool.free(projectile);
        }

        active.clear();

        pool.clear();
    }
}
