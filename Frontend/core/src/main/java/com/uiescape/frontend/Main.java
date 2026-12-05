
package com.uiescape.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;

import com.uiescape.frontend.gameplay.GameSession;
import com.uiescape.frontend.level.Level;
import com.uiescape.frontend.player.PlayerStats;
import com.uiescape.frontend.state.GameManager;

public class  Main extends ApplicationAdapter {

    // Enable only during development.
    private static final boolean DEBUG_LEVEL_SELECT = true;

    private GameSession session;
    private GameHUD hud;
    private GameManager gameManager;

    private PlayerStats.Listener gameStateListener;

    private int stageIndex;
    private boolean startingBananaWeapon;

    private float shootCooldown;

    @Override
    public void create() {

        session = new GameSession();

        hud = new GameHUD();

        gameManager = new GameManager();

        gameStateListener =
            gameManager::onStatsChanged;

        gameManager.showMenu();
    }

    private void startStage(int newStageIndex, PlayerStats startingStats) {
        disposeStage();
        if (!Level.isReady(newStageIndex)) {
            Gdx.app.error(
                "Main",
                "Stage tidak tersedia: "
                    + newStageIndex
            );
            gameManager.showVictory();

            return;
        }

        stageIndex = newStageIndex;

        // Level 2 always starts with banana weapon.
        startingBananaWeapon =
            carryBananaWeapon
                || stageIndex == 1;

        // Initialize gameplay session
        session.loadStage(
            stageIndex,
            startingLives,
            startingBananaWeapon
        );

        player.setCollisions(
            level.getCollisions()
        );

        // PLAYER DATA
        stats = startingStats;

        Rectangle monkeySpawn = level.getMonkeySpawn();
        monkey = new Monkey(monkeySpawn.x, monkeySpawn.y,
            level.getPatrolMinY(), level.getPatrolMaxY());

        projectiles = new ProjectileSystem(bananaImage, peelAnimation);
        mediator = new InteractionMediator(level, new InventoryAdapter(stats));

        // OBSERVER

        // Register HUD observer
        hud.setStats(stats);

        // Enter playing state
        gameManager.startPlaying();

        // Register game state observer
        stats.addListener(
            gameStateListener
        );

        shootCooldown = 0f;
    }

    // =========================
    // GAME FLOW
    // =========================

    private void handleGameFlow() {
        GameManager.Action action = gameManager.handleInput();

        switch (action) {

            case START:
                startStage(
                    0,
                    new PlayerStats(PlayerStats.MAX_LIVES)
                );
                break;

            case RESTART:
                startStage(
                    stageIndex,
                    new PlayerStats(PlayerStats.MAX_LIVES)
                );
                break;

            case NEXT:
                int nextIndex = stageIndex + 1;
                if (Level.isReady(nextIndex)) {
                    PlayerStats nextStats = stats.createNextStageStats();
                    startStage(
                        nextIndex,
                        nextStats
                    );
                } else {
                    disposeStage();
                    gameManager.showVictory();
                }
                break;

            case MENU:
                disposeStage();
                gameManager.showMenu();
                break;

            default:
                break;
        }
    }

    private void updatePlaying(float delta) {
        if (level == null) {
            return;
        }

        // UPDATE PLAYER
        stats.update(delta);
        player.update(delta);

        // ITEM DAN INTERAKSI
        mediator.update(
            player.getBounds(),
            Gdx.input.isKeyJustPressed(Input.Keys.E),
            delta
        );

        // PLAYER SHOOT
        shootCooldown = Math.max(
            0f, shootCooldown - delta
        );

        if (shootCooldown <= 0f && player.isAttackRequested(stats)) {
            projectiles.shoot(
                false,
                player.getShootX(),
                player.getShootY(),
                player.getFacingX(),
                player.getFacingY()
            );
            shootCooldown = 0.25f;
        }

        // MONKEY MOVEMENT
        monkey.update(delta);

        // PROJECTILE COLLISION DAN DAMAGE
        projectiles.update(
            delta,
            player,
            stats,
            monkey,
            level
        );

        // UPDATE PLAYER DAMAGE EFFECT
        player.updateDamageEffect(delta, stats);

        // GAME OVER CHECK
        if (!gameManager.isPlaying()) {
            return;
        }

        // MONKEY SHOOT
        monkey.tryShoot(
            player,
            projectiles
        );

        // CEK FINISH
        if (mediator.checkFinish(player.getBounds(), monkey.isStunned())) {
            gameManager.completeLevel();
        }
    }

    private void renderStage() {
        if (level == null) {
            return;
        }

        // MAP BACKGROUND
        level.renderBackground();

        batch.setProjectionMatrix(
            level.getCamera().combined
        );

        batch.begin();

        // ITEMS
        level.renderItems(batch);
        mediator.renderDrops(batch, bananaImage);

        // MONKEY
        monkey.render(batch);

        // PLAYER
        player.render(batch);

        // PROJECTILES
        projectiles.render(batch);

        batch.end();

        // MAP FOREGROUND
        level.renderForeground();

        // HUD
        hud.renderPlaying(
            stageIndex + 1,
            mediator.getMessage(
                player.getBounds()
            )
        );
    }

    @Override
    public void render() {

        float delta = Math.min(
            Gdx.graphics.getDeltaTime(),
            0.05f
        );

        // Clear screen
        Gdx.gl.glClearColor(
            0.15f,
            0.15f,
            0.2f,
            1f
        );

        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT
        );

        // Handle current game state
        handleGameFlow();

        // Update only when playing
        if (gameManager.isPlaying()) {

            boolean levelCompleted =
                session.update(delta);

            if (levelCompleted
                && gameManager.isPlaying()) {

                gameManager.completeLevel();
            }
        }

        // Render gameplay
        if (session.hasStage()) {

            session.render();

            hud.renderPlaying(
                stageIndex + 1,
                session.getInteractionMessage()
            );
        }

        // Render menu and state overlays
        hud.renderOverlay(
            gameManager.getState(),
            stageIndex + 1
        );
    }

    // =========================
    // WINDOW RESIZE
    // =========================

    @Override
    public void resize(
        int width,
        int height
    ) {

        if (session != null) {

            session.resize(
                width,
                height
            );
        }

        if (hud != null) {

            hud.resize(
                width,
                height
            );
        }
    }

    // =========================
    // RESOURCE CLEANUP
    // =========================

    private void clearStage() {

        if (hud != null) {

            hud.setStats(null);
        }

        if (session == null) {
            return;
        }

        PlayerStats stats =
            session.getStats();

        // Remove old game state observer
        if (stats != null
            && gameStateListener != null) {

            stats.removeListener(
                gameStateListener
            );
        }

        session.clearStage();
    }

    @Override
    public void dispose() {

        clearStage();

        if (session != null) {

            session.dispose();
            session = null;
        }

        if (hud != null) {

            hud.dispose();
            hud = null;
        }
    }
}

