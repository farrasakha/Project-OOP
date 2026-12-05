
package com.uiescape.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;

import com.uiescape.frontend.audio.AudioManager;
import com.uiescape.frontend.gameplay.GameSession;
import com.uiescape.frontend.level.Level;
import com.uiescape.frontend.player.PlayerStats;
import com.uiescape.frontend.state.GameManager;

public class Main extends ApplicationAdapter {

    // Development shortcut.
    private static final boolean DEBUG_LEVEL_SELECT =
        true;

    private GameSession session;
    private GameHUD hud;
    private GameManager gameManager;

    private AudioManager audioManager;
    private PlayerStats.Listener gameStateListener;

    private GameManager.State previousAudioState;
    private boolean applicationPaused;
    private int stageIndex;

    private boolean startingBananaWeapon;

    // =========================
    // APPLICATION INITIALIZATION
    // =========================

    @Override
    public void create() {

        audioManager = new AudioManager();

        session = new GameSession();

        session.setAudioManager(audioManager);

        hud = new GameHUD();

        gameManager = new GameManager();

        gameStateListener =
            gameManager::onStatsChanged;

        gameManager.showMenu();

        syncAudioState();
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

        // Level 2 starts with banana.

        startingBananaWeapon =

            carryBananaWeapon

                || stageIndex == 1;

        session.loadStage(

            stageIndex,

            startingLives,

            startingBananaWeapon
        );

        PlayerStats stats =
            session.getStats();

        // HUD observer.

        hud.setStats(stats);

        // Audio observer.

        audioManager.attach(stats);

        // Enter playing state.

        gameManager.startPlaying();

        // Game state observer.

        stats.addListener(
            gameStateListener
        );

        // Restart or next level begins
        // a new gameplay music session.

        audioManager.stopMusic();

        previousAudioState = null;
    }

    // =========================
    // GAME FLOW
    // =========================

    private void handleGameFlow() {

        // Level 2 testing shortcut.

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

        int nextIndex =
            stageIndex + 1;

        if (!Level.isReady(nextIndex)) {

            clearStage();

            gameManager.showVictory();

            return;
        }

        PlayerStats stats =
            session.getStats();

        if (stats == null || stats.isDead()) {

            return;
        }

        PlayerStats nextStats =
            stats.createNextStageStats();

        startStage(

            nextIndex,

            nextStats.getLives(),

            nextStats.hasBananaWeapon()
        );
    }

    // =========================
    // AUDIO STATE SYNCHRONIZATION
    // =========================

    private void syncAudioState() {

        if (audioManager == null

            || gameManager == null

            || applicationPaused) {

            return;
        }

        GameManager.State currentState =
            gameManager.getState();

        if (currentState == previousAudioState) {

            return;
        }

        switch (currentState) {

            case MAIN_MENU:

                audioManager.playMenuMusic();

                break;

            case PLAYING:

                if (previousAudioState
                    == GameManager.State.PAUSED) {

                    audioManager.resumeMusic();

                } else {

                    audioManager.playGameplayMusic();
                }

                break;

            case PAUSED:

                audioManager.pauseMusic();

                break;

            case LEVEL_COMPLETE:

            case GAME_OVER:

            case VICTORY:

                audioManager.stopMusic();

                break;

            default:

                break;
        }

        previousAudioState = currentState;
    }

    // =========================
    // GAME LOOP
    // =========================

    @Override
    public void render() {

        if (applicationPaused) {

            return;
        }

        float delta = Math.min(

            Gdx.graphics.getDeltaTime(),

            0.05f
        );

        Gdx.gl.glClearColor(

            0.15f,

            0.15f,

            0.2f,

            1f
        );

        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT
        );

        // Handle menu and game state input.

        handleGameFlow();

        // Pause music immediately if
        // the game enters PAUSED state.

        syncAudioState();

        // Gameplay updates only when playing.

        if (gameManager.isPlaying()) {

            boolean levelCompleted =
                session.update(delta);

            if (levelCompleted

                && gameManager.isPlaying()) {

                gameManager.completeLevel();
            }
        }

        // Gameplay may have triggered
        // GAME_OVER or LEVEL_COMPLETE.

        syncAudioState();

        // Gameplay rendering.

        if (session.hasStage()) {

            session.render();

            hud.renderPlaying(

                stageIndex + 1,

                session.getInteractionMessage()
            );
        }

        // Render state overlays.

        hud.renderOverlay(

            gameManager.getState(),

            stageIndex + 1
        );
    }

    // =========================
    // APPLICATION PAUSE
    // =========================

    @Override
    public void pause() {

        applicationPaused = true;

        if (audioManager != null) {

            audioManager.pauseMusic();
        }

        if (gameManager != null

            && gameManager.isPlaying()) {

            gameManager.togglePause();
        }
    }

    @Override
    public void resume() {

        applicationPaused = false;

        if (gameManager == null

            || audioManager == null) {

            return;
        }

        if (gameManager.getState()
            == GameManager.State.MAIN_MENU) {

            audioManager.resumeMusic();
        }

        // Gameplay remains paused until
        // the player explicitly resumes it.

        syncAudioState();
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
    // STAGE CLEANUP
    // =========================

    private void clearStage() {

        if (audioManager != null) {

            audioManager.detach();
        }

        if (hud != null) {

            hud.setStats(null);
        }

        if (session == null) {

            return;
        }

        PlayerStats stats =
            session.getStats();

        if (stats != null

            && gameStateListener != null) {

            stats.removeListener(
                gameStateListener
            );
        }

        session.clearStage();
    }

    // =========================
    // APPLICATION CLEANUP
    // =========================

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

        if (audioManager != null) {

            audioManager.dispose();

            audioManager = null;
        }
    }
}
