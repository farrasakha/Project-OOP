package com.uiescape.frontend.gameplay;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import com.uiescape.frontend.audio.AudioManager;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;
import com.uiescape.frontend.player.WeaponType;

import com.uiescape.frontend.level.Level;
import com.uiescape.frontend.level.InteractionMediator;
import com.uiescape.frontend.level.InventoryAdapter;

import com.uiescape.frontend.level.EntityFactory.EnemyType;
import com.uiescape.frontend.level.EntityFactory.EnemySpawn;

import com.uiescape.frontend.input.InputHandler;

import com.uiescape.frontend.enemy.Enemy;
import com.uiescape.frontend.enemy.Monkey;
import com.uiescape.frontend.enemy.Lizard;
import com.uiescape.frontend.enemy.Squirrel;

import com.uiescape.frontend.projectiles.ProjectileType;
import com.uiescape.frontend.projectiles.ProjectileSystem;

public class GameSession {

    private static final float BANANA_COOLDOWN = 0.25f;
    private static final float ACORN_COOLDOWN = 0.35f;

    // =========================
    // SHARED RESOURCES
    // =========================

    private final SpriteBatch batch;

    private final AudioManager audio;

    private final Texture fruitSheet;

    private final TextureRegion bananaImage;

    private final Animation<TextureRegion> peelAnimation;

    // =========================
    // GAMEPLAY COMPONENTS
    // =========================

    private Level level;

    private Player player;

    private PlayerStats stats;

    private final Array<Enemy> enemies = new Array<>();

    private Monkey monkey;

    private ProjectileSystem projectiles;

    private InteractionMediator mediator;

    private InputHandler inputHandler;

    private boolean[] previousStunStates = new boolean[0];

    private boolean interactRequested;

    private float shootCooldown;

    private float animationTime;

    // =========================
    // INITIALIZATION
    // =========================

    public GameSession() {

        batch = new SpriteBatch();

        audio = new AudioManager();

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

        Rectangle spawn = level.getPlayerSpawn();

        // Initialize player.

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

        // Initialize player stats.

        stats = new PlayerStats(
            startingLives
        );

        // Level 2 starts with Banana Weapon.

        if (carryBananaWeapon || stageIndex == 1) {

            stats.unlockBananaWeapon();
        }

        // Observer Pattern.

        stats.addEventListener(audio);

        // Factory Pattern.

        registerEnemyCreators();

        createEnemies();

        previousStunStates = new boolean[enemies.size];

        // Object Pool Pattern.

        projectiles = new ProjectileSystem(
            bananaImage,
            level.getNutImage(),
            peelAnimation
        );

        // Mediator and Adapter Pattern.

        mediator = new InteractionMediator(
            level,
            new InventoryAdapter(stats)
        );

        // Command Pattern.

        inputHandler = new InputHandler(
            player,
            stats,
            this::shootActiveWeapon,
            () -> interactRequested = true
        );

        // Reset stage data.

        shootCooldown = 0f;

        animationTime = 0f;

        interactRequested = false;

        resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
    }

    // =========================
    // ENEMY FACTORY
    // =========================

    private void registerEnemyCreators() {

        // Register Lizard creator.

        level.registerEnemyCreator(
            EnemyType.LIZARD,

            spawn -> new Lizard(
                spawn.x(),
                spawn.y(),
                spawn.minX(),
                spawn.maxX()
            )
        );

        // Register Squirrel creator.

        level.registerEnemyCreator(
            EnemyType.SQUIRREL,

            spawn -> new Squirrel(
                spawn.x(),
                spawn.y()
            )
        );
    }

    private void createEnemies() {

        for (EnemySpawn spawn : level.getEnemySpawns()) {

            if (!level.supportsEnemy(spawn.type())) {

                Gdx.app.error(
                    "GameSession",
                    "Unsupported enemy: " + spawn.type()
                );

                continue;
            }

            Enemy enemy = level.createEnemy(spawn);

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
            || stats.isDead()
            || stats.isStageCompleted()) {

            return false;
        }

        animationTime += delta;

        // Update player damage immunity.

        stats.update(delta);

        // Movement Command.

        inputHandler.handleMovement(delta);

        // Interaction Command.

        interactRequested = false;

        inputHandler.handleInteraction(delta);

        // Interaction Mediator.

        mediator.update(
            player.getBounds(),
            interactRequested,
            delta
        );

        // Update shooting cooldown.

        shootCooldown = Math.max(
            0f,
            shootCooldown - delta
        );

        // Switch weapon and shoot.

        inputHandler.handleCombat(delta);

        // =========================
        // ENEMY MOVEMENT STRATEGY
        // =========================

        for (int i = 0; i < enemies.size; i++) {

            Enemy enemy = enemies.get(i);

            enemy.update(
                delta,
                level
            );

            previousStunStates[i] =
                enemy.isStunned();
        }

        // =========================
        // PROJECTILE SYSTEM
        // =========================

        projectiles.update(
            delta,
            player,
            stats,
            enemies,
            level
        );

        // Play sound when enemy becomes stunned.

        for (int i = 0; i < enemies.size; i++) {

            if (!previousStunStates[i]
                && enemies.get(i).isStunned()) {

                audio.playSfx("stun");
            }
        }

        // Stop gameplay if player dies.

        if (stats.isDead()) {

            return false;
        }

        // =========================
        // ENEMY ATTACK STRATEGY
        // =========================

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

        // =========================
        // LEVEL COMPLETION
        // =========================

        return checkFinish();
    }

    // =========================
    // FINISH CONDITION
    // =========================

    private boolean checkFinish() {

        boolean monkeyStunned =
            monkey != null && monkey.isStunned();

        boolean completed = mediator.checkFinish(
            player.getBounds(),
            monkeyStunned
        );

        if (completed) {

            return stats.markStageCompleted();
        }

        return false;
    }

    // =========================
    // ACTIVE WEAPON
    // =========================

    private void shootActiveWeapon() {

        if (!hasStage()) {

            return;
        }

        WeaponType weapon =
            stats.getActiveWeapon();

        if (weapon == WeaponType.NONE) {

            return;
        }

        shootPlayer(
            weapon.getProjectileType()
        );
    }

    // =========================
    // PLAYER PROJECTILE
    // =========================

    public boolean shootPlayer(
        ProjectileType type
    ) {

        if (!hasStage()
            || stats.isDead()
            || stats.isStageCompleted()
            || shootCooldown > 0f
            || type == null) {

            return false;
        }

        // Check Banana Weapon ownership.

        if (type == ProjectileType.BANANA
            && !stats.hasBananaWeapon()) {

            return false;
        }

        // Check Acorn Weapon ownership.

        if (type == ProjectileType.ACORN
            && !stats.hasNutWeapon()) {

            return false;
        }

        // Calculate projectile spawn position.

        float x =
            player.getShootX()
                + (10f - type.getWidth()) / 2f;

        float y =
            player.getShootY()
                + (10f - type.getHeight()) / 2f;

        // Shoot projectile using Object Pool.

        boolean fired = projectiles.shoot(
            type,
            false,
            x,
            y,
            player.getFacingX(),
            player.getFacingY()
        );

        if (fired) {

            // Set weapon cooldown.

            shootCooldown =
                type == ProjectileType.BANANA
                    ? BANANA_COOLDOWN
                    : ACORN_COOLDOWN;

            // Play weapon sound.

            audio.playSfx(
                type == ProjectileType.BANANA
                    ? "banana"
                    : "acorn"
            );
        }

        return fired;
    }

    // =========================
    // GAMEPLAY RENDER
    // =========================

    public void render() {

        if (!hasStage()) {

            return;
        }

        // Render map background.

        level.renderBackground();

        batch.setProjectionMatrix(
            level.getCamera().combined
        );

        batch.begin();

        // Render map items.

        level.renderItems(batch);

        // Render chest rewards.

        mediator.renderDrops(
            batch,
            bananaImage
        );

        // Render all enemies using polymorphism.

        for (Enemy enemy : enemies) {

            enemy.render(batch);
        }

        // Player blinks during damage immunity.

        boolean visible =
            !stats.isInvulnerable()
                || ((int) (animationTime * 12f)) % 2 == 0;

        if (visible) {

            player.render(batch);
        }

        // Render projectiles.

        projectiles.render(batch);

        batch.end();

        // Render objects in front of player.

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

        return level != null
            && player != null
            && stats != null
            && mediator != null
            && projectiles != null
            && inputHandler != null;
    }

    public PlayerStats getStats() {

        return stats;
    }

    // =========================
    // RESPONSIVE HUD GETTERS
    // =========================

    public float getWorldWidth() {

        return level != null
            ? level.getWorldWidth()
            : 0f;
    }

    public float getWorldHeight() {

        return level != null
            ? level.getWorldHeight()
            : 0f;
    }

    // =========================
    // AUDIO GETTER
    // =========================

    public AudioManager getAudio() {

        return audio;
    }

    // =========================
    // INTERACTION MESSAGE
    // =========================

    public String getInteractionMessage() {

        if (!hasStage()) {

            return "";
        }

        return mediator.getMessage(
            player.getBounds()
        );
    }

    // =========================
    // STAGE CLEANUP
    // =========================

    public void clearStage() {

        // Remove audio observer.

        if (stats != null) {

            stats.removeEventListener(audio);
        }

        // Release input handler.

        inputHandler = null;

        // Release projectiles.

        if (projectiles != null) {

            projectiles.clear();

            projectiles = null;
        }

        // Release enemy resources.

        for (Enemy enemy : enemies) {

            enemy.dispose();
        }

        enemies.clear();

        monkey = null;

        // Release player resources.

        if (player != null) {

            player.dispose();

            player = null;
        }

        // Release level resources.

        if (level != null) {

            level.dispose();

            level = null;
        }

        // Reset gameplay components.

        mediator = null;

        stats = null;

        shootCooldown = 0f;

        animationTime = 0f;

        interactRequested = false;

        previousStunStates = new boolean[0];
    }

    // =========================
    // APPLICATION CLEANUP
    // =========================

    public void dispose() {

        clearStage();

        audio.dispose();

        batch.dispose();

        fruitSheet.dispose();
    }
}
