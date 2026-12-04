
package com.uiescape.frontend.gameplay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.Rectangle;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.level.Level;
import com.uiescape.frontend.level.InteractionMediator;

import com.uiescape.frontend.enemy.Monkey;
import com.uiescape.frontend.projectiles.ProjectileSystem;

public class GameSession {

    private static final float SHOOT_COOLDOWN = 0.25f;

    // Rendering resources
    private final SpriteBatch batch;

    // Weapon assets
    private final Texture fruitSheet;
    private final TextureRegion bananaImage;

    private final Animation<TextureRegion> peelAnimation;

    // Gameplay components
    private Level level;
    private Player player;
    private PlayerStats stats;

    private Monkey monkey;
    private ProjectileSystem projectiles;
    private InteractionMediator mediator;

    private float shootCooldown;
    private float animationTime;

    // =========================
    // INITIALIZATION
    // =========================

    public GameSession() {

        batch = new SpriteBatch();

        fruitSheet = new Texture(
            "items/Fruit+.png"
        );

        fruitSheet.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        bananaImage = new TextureRegion(
            fruitSheet,
            112, 0, 16, 16
        );

        peelAnimation = new Animation<>(
            0.15f,

            new TextureRegion(
                fruitSheet,
                112, 64, 16, 16
            ),

            new TextureRegion(
                fruitSheet,
                112, 80, 16, 16
            )
        );
    }

    // =========================
    // LOAD STAGE
    // =========================

    public void loadStage(
        int stageIndex,
        int startingLives,
        boolean carryBananaWeapon
    ) {

        clearStage();

        // Load map
        level = new Level(stageIndex);

        Rectangle spawn =
            level.getPlayerSpawn();

        // Create player
        player = new Player(
            spawn.x,
            spawn.y
        );

        player.setWorldSize(
            level.getWorldWidth(),
            level.getWorldHeight()
        );

        player.setCollisions(
            level.getCollisions()
        );

        // Initialize player inventory
        stats = new PlayerStats(
            startingLives
        );

        // Level 2 always starts with banana weapon.
        if (carryBananaWeapon || stageIndex == 1) {

            stats.unlockBananaWeapon();
        }

        // Create monkey
        Rectangle monkeySpawn =
            level.getMonkeySpawn();

        monkey = new Monkey(
            monkeySpawn.x,
            monkeySpawn.y,
            level.getPatrolMinY(),
            level.getPatrolMaxY()
        );

        // Initialize projectile system
        projectiles = new ProjectileSystem(
            bananaImage,
            peelAnimation
        );

        // Connect inventory to interaction system
        mediator = new InteractionMediator(
            level,
            new InventoryAdapter(stats)
        );

        shootCooldown = 0f;
        animationTime = 0f;
    }

    // =========================
    // GAMEPLAY UPDATE
    // =========================

    public boolean update(float delta) {

        if (!hasStage() || stats.isDead()) {
            return false;
        }

        animationTime += delta;

        // Update player and immunity
        stats.update(delta);
        player.update(delta);

        // Handle item and chest interactions
        mediator.update(
            player.getBounds(),

            Gdx.input.isKeyJustPressed(
                Input.Keys.E
            ),

            delta
        );

        // Update shooting cooldown
        shootCooldown = Math.max(
            0f,
            shootCooldown - delta
        );

        handleShooting();

        // Update enemy movement
        monkey.update(delta);

        // Update projectile movement and collision
        projectiles.update(
            delta,
            player,
            stats,
            monkey,
            level
        );

        // Prevent further gameplay when player dies
        if (stats.isDead()) {
            return false;
        }

        // Enemy attack
        monkey.tryShoot(
            player,
            projectiles
        );

        // Return whether the level is completed
        return mediator.checkFinish(
            player.getBounds(),
            monkey.isStunned()
        );
    }

    // =========================
    // PLAYER SHOOTING
    // =========================

    private void handleShooting() {

        if (!stats.hasBananaWeapon()) {
            return;
        }

        if (shootCooldown > 0f) {
            return;
        }

        if (!Gdx.input.isKeyJustPressed(
            Input.Keys.SPACE
        )) {
            return;
        }

        projectiles.shoot(
            false,

            player.getShootX(),
            player.getShootY(),

            player.getFacingX(),
            player.getFacingY()
        );

        shootCooldown = SHOOT_COOLDOWN;
    }

    // =========================
    // GAMEPLAY RENDERING
    // =========================

    public void render() {

        if (!hasStage()) {
            return;
        }

        // Render map background
        level.renderBackground();

        batch.setProjectionMatrix(
            level.getCamera().combined
        );

        batch.begin();

        // Render coins, keys and chests
        level.renderItems(batch);

        // Render rewards dropped by chests
        mediator.renderDrops(
            batch,
            bananaImage
        );

        // Render enemy
        monkey.render(batch);

        // Blink while player is invulnerable
        boolean visible =
            !stats.isInvulnerable()
                || ((int) (animationTime * 12f)) % 2 == 0;

        if (visible) {
            player.render(batch);
        }

        // Render active projectiles
        projectiles.render(batch);

        batch.end();

        // Render objects in front of player
        level.renderForeground();
    }

    // =========================
    // WINDOW RESIZE
    // =========================

    public void resize(
        int width,
        int height
    ) {

        if (level != null) {

            level.resize(
                width,
                height
            );
        }
    }

    // =========================
    // SESSION INFORMATION
    // =========================

    public boolean hasStage() {

        return level != null;
    }

    public PlayerStats getStats() {

        return stats;
    }

    public String getInteractionMessage() {

        if (!hasStage() || mediator == null) {

            return "";
        }

        return mediator.getMessage(
            player.getBounds()
        );
    }

    // =========================
    // RESOURCE CLEANUP
    // =========================

    public void clearStage() {

        if (projectiles != null) {

            projectiles.clear();
            projectiles = null;
        }

        if (monkey != null) {

            monkey.dispose();
            monkey = null;
        }

        if (player != null) {

            player.dispose();
            player = null;
        }

        if (level != null) {

            level.dispose();
            level = null;
        }

        mediator = null;
        stats = null;

        shootCooldown = 0f;
        animationTime = 0f;
    }

    public void dispose() {

        clearStage();

        batch.dispose();
        fruitSheet.dispose();
    }

    // =========================
    // INVENTORY ADAPTER
    // =========================

    private static final class InventoryAdapter
        implements InteractionMediator.Inventory {

        private final PlayerStats stats;

        InventoryAdapter(PlayerStats stats) {

            this.stats = stats;
        }

        @Override
        public void addCoin() {

            stats.addCoin();
        }

        @Override
        public void addKey() {

            stats.addKey();
        }

        @Override
        public boolean useKey() {

            return stats.useKey();
        }

        @Override
        public boolean addLife() {

            return stats.addLife();
        }

        @Override
        public void unlockBananaWeapon() {

            stats.unlockBananaWeapon();
        }

        @Override
        public void unlockNutWeapon() {

            stats.unlockNutWeapon();
        }

        @Override
        public void unlockSecretCollectible() {

            stats.unlockSecretCollectible();
        }

        @Override
        public boolean hasMap() {

            return stats.hasMap();
        }

        @Override
        public boolean exchangeMap(int cost) {

            return stats.exchangeMap(cost);
        }
    }
}

