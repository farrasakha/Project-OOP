
package com.uiescape.frontend.gameplay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.Rectangle;

import com.badlogic.gdx.utils.Array;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.level.Level;
import com.uiescape.frontend.level.InteractionMediator;

import com.uiescape.frontend.level.EntityFactory.EnemyType;
import com.uiescape.frontend.level.EntityFactory.EnemySpawn;

import com.uiescape.frontend.enemy.Enemy;
import com.uiescape.frontend.enemy.Monkey;
import com.uiescape.frontend.enemy.Lizard;
import com.uiescape.frontend.enemy.Squirrel;

import com.uiescape.frontend.projectiles.ProjectileType;
import com.uiescape.frontend.projectiles.ProjectileSystem;

public class GameSession {

    private static final float BANANA_COOLDOWN = 0.25f;

    private static final float ACORN_COOLDOWN = 0.35f;

    private final SpriteBatch batch;

    private final Texture fruitSheet;

    private final TextureRegion bananaImage;

    private final Animation<TextureRegion> peelAnimation;

    private Level level;

    private Player player;

    private PlayerStats stats;

    private final Array<Enemy> enemies =
        new Array<>();

    // Reference used by Level 1 finish condition.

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
            112, 0,
            16, 16
        );

        peelAnimation = new Animation<>(
            0.15f,

            new TextureRegion(
                fruitSheet,
                112, 64,
                16, 16
            ),

            new TextureRegion(
                fruitSheet,
                112, 80,
                16, 16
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

        level = new Level(stageIndex);

        Rectangle spawn =
            level.getPlayerSpawn();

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

        stats = new PlayerStats(
            startingLives
        );

        // Level 2 always starts with banana.

        if (carryBananaWeapon || stageIndex == 1) {

            stats.unlockBananaWeapon();
        }

        // Factory initialization.

        registerEnemyCreators();

        createEnemies();

        // Shared pool for banana and acorn.

        projectiles = new ProjectileSystem(
            bananaImage,
            level.getNutImage(),
            peelAnimation
        );

        mediator = new InteractionMediator(
            level,
            new InventoryAdapter(stats)
        );

        shootCooldown = 0f;

        animationTime = 0f;
    }

    // =========================
    // FACTORY INTEGRATION
    // =========================

    private void registerEnemyCreators() {

        // Monkey already registered
        // by EntityFactory.

        level.registerEnemyCreator(

            EnemyType.LIZARD,

            spawn -> new Lizard(
                spawn.x(),
                spawn.y(),
                spawn.minX(),
                spawn.maxX()
            )
        );

        level.registerEnemyCreator(

            EnemyType.SQUIRREL,

            spawn -> new Squirrel(
                spawn.x(),
                spawn.y()
            )
        );
    }

    private void createEnemies() {

        for (EnemySpawn spawn
            : level.getEnemySpawns()) {

            if (!level.supportsEnemy(
                spawn.type()
            )) {

                Gdx.app.error(
                    "GameSession",

                    "Unsupported enemy: "
                        + spawn.type()
                );

                continue;
            }

            Enemy enemy =
                level.createEnemy(spawn);

            enemies.add(enemy);

            if (enemy instanceof Monkey) {

                monkey = (Monkey) enemy;
            }
        }

        Gdx.app.log(
            "GameSession",

            "Created enemies: " + enemies.size
        );
    }

    // =========================
    // GAMEPLAY UPDATE
    // =========================

    public boolean update(float delta) {

        if (!hasStage()
            || stats.isDead()) {

            return false;
        }

        animationTime += delta;

        stats.update(delta);

        player.update(delta);

        mediator.update(
            player.getBounds(),

            Gdx.input.isKeyJustPressed(
                Input.Keys.E
            ),

            delta
        );

        shootCooldown = Math.max(
            0f,
            shootCooldown - delta
        );

        handleShooting();

        // Update every enemy using its strategy.

        for (Enemy enemy : enemies) {

            enemy.update(
                delta,
                level
            );
        }

        // Update shared projectile system.

        projectiles.update(
            delta,
            player,
            stats,
            enemies,
            level
        );

        if (stats.isDead()) {

            return false;
        }

        // Run each enemy attack strategy.

        for (Enemy enemy : enemies) {

            enemy.attack(
                player,
                stats,
                projectiles,
                delta
            );

            if (stats.isDead()) {

                return false;
            }
        }

        // Preserve original mediator API.
        // Level 2 finish condition will be updated
        // in Diva's InteractionMediator.

        boolean monkeyStunned =
            monkey != null
                && monkey.isStunned();

        return mediator.checkFinish(
            player.getBounds(),
            monkeyStunned
        );
    }

    // =========================
    // PLAYER SHOOTING
    // =========================

    private void handleShooting() {

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.SPACE
        )) {

            // Existing input behavior.
            // Weapon selection is added
            // by the Player System.

            shootPlayer(
                ProjectileType.BANANA
            );
        }
    }

    public boolean shootPlayer(
        ProjectileType type
    ) {

        if (!hasStage()
            || stats.isDead()
            || shootCooldown > 0f
            || type == null) {

            return false;
        }

        if (type == ProjectileType.BANANA
            && !stats.hasBananaWeapon()) {

            return false;
        }

        if (type == ProjectileType.ACORN
            && !stats.hasNutWeapon()) {

            return false;
        }

        // Maintain the original banana spawn point
        // and compensate for different sprite sizes.

        float x = player.getShootX()
            + (10f - type.getWidth()) / 2f;

        float y = player.getShootY()
            + (10f - type.getHeight()) / 2f;

        boolean fired = projectiles.shoot(
            type,

            false,

            x,
            y,

            player.getFacingX(),
            player.getFacingY()
        );

        if (fired) {

            shootCooldown =
                type == ProjectileType.BANANA
                    ? BANANA_COOLDOWN
                    : ACORN_COOLDOWN;
        }

        return fired;
    }

    // =========================
    // GAMEPLAY RENDERING
    // =========================

    public void render() {

        if (!hasStage()) {

            return;
        }

        level.renderBackground();

        batch.setProjectionMatrix(
            level.getCamera().combined
        );

        batch.begin();

        level.renderItems(batch);

        mediator.renderDrops(
            batch,
            bananaImage
        );

        // Polymorphic enemy rendering.

        for (Enemy enemy : enemies) {

            enemy.render(batch);
        }

        // Blink during player invulnerability.

        boolean visible =

            !stats.isInvulnerable()

                || ((int) (animationTime * 12f))
                % 2 == 0;

        if (visible) {

            player.render(batch);
        }

        projectiles.render(batch);

        batch.end();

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

        if (!hasStage()
            || mediator == null) {

            return "";
        }

        return mediator.getMessage(
            player.getBounds()
        );
    }

    // =========================
    // CLEANUP
    // =========================

    public void clearStage() {

        // Release projectiles before textures.

        if (projectiles != null) {

            projectiles.clear();

            projectiles = null;
        }

        // Release all enemy resources.

        for (Enemy enemy : enemies) {

            enemy.dispose();
        }

        enemies.clear();

        monkey = null;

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

