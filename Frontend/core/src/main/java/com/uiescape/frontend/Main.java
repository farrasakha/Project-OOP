
package com.uiescape.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;

import com.uiescape.frontend.gameplay.GameSession;
import com.uiescape.frontend.level.Level;
import com.uiescape.frontend.player.PlayerStats;
import com.uiescape.frontend.state.GameManager;

public class Main extends ApplicationAdapter {

    // Enable only during development.
    private static final boolean DEBUG_LEVEL_SELECT = true;

    private GameSession session;
    private GameHUD hud;
    private GameManager gameManager;

    private PlayerStats.Listener gameStateListener;

    private int stageIndex;
    private boolean startingBananaWeapon;

    // =========================
    // APPLICATION INITIALIZATION
    // =========================

    @Override
    public void create() {

        session = new GameSession();

        hud = new GameHUD();

        gameManager = new GameManager();

        gameStateListener =
            gameManager::onStatsChanged;

        gameManager.showMenu();
    }

    // =========================
    // START STAGE
    // =========================

    private void startStage(
        int newStageIndex,
        int startingLives,
        boolean carryBananaWeapon
    ) {

        clearStage();

        // Check stage availability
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

        PlayerStats stats = session.getStats();

        // Register HUD observer
        hud.setStats(stats);

        // Enter playing state
        gameManager.startPlaying();

        // Register game state observer
        stats.addListener(
            gameStateListener
        );
    }

    // =========================
    // GAME FLOW
    // =========================

    private void handleGameFlow() {

        // Shortcut for Level 2 testing
        if (DEBUG_LEVEL_SELECT

            && gameManager.getState()
            == GameManager.State.MAIN_MENU

            && Gdx.input.isKeyJustPressed(
            Input.Keys.F2
        )

            && Level.isReady(1)) {

            startStage(
                1,
                PlayerStats.MAX_LIVES,
                true
            );

            return;
        }

        GameManager.Action action =
            gameManager.handleInput();

        switch (action) {

            case START:

                startStage(
                    0,
                    PlayerStats.MAX_LIVES,
                    false
                );

                break;

            case RESTART:

                startStage(
                    stageIndex,
                    PlayerStats.MAX_LIVES,
                    startingBananaWeapon
                );

                break;

            case NEXT:

                nextStage();

                break;

            case MENU:

                clearStage();

                gameManager.showMenu();

                break;

            default:
                break;
        }
    }

    // =========================
    // LEVEL PROGRESSION
    // =========================

    private void nextStage() {

        int nextIndex = stageIndex + 1;

        if (!Level.isReady(nextIndex)) {

            clearStage();

            gameManager.showVictory();

            return;
        }

        PlayerStats stats = session.getStats();

        if (stats == null) {
            return;
        }

        int remainingLives =
            stats.getLives();

        boolean keepBananaWeapon =
            stats.hasBananaWeapon();

        startStage(
            nextIndex,
            remainingLives,
            keepBananaWeapon
        );
    }

    // =========================
    // GAME LOOP
    // =========================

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

    player.updateDamageEffect(delta, stats);
    stats.update(delta);
}

