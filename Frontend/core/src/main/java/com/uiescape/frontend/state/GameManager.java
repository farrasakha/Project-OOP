package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;

import com.uiescape.frontend.GameHUD;
import com.uiescape.frontend.gameplay.GameSession;

import com.uiescape.frontend.level.Level;
import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.input.Command;
import com.uiescape.frontend.input.InputHandler;
import com.uiescape.frontend.input.PauseCommand;

import com.uiescape.frontend.audio.AudioManager;
import com.uiescape.frontend.ui.MenuRenderer;

import com.uiescape.frontend.service.AuthService;
import com.uiescape.frontend.service.ProgressService;
import com.uiescape.frontend.service.ProgressService.Progress;

import com.uiescape.frontend.service.HybridAccountService;
import com.uiescape.frontend.service.AccountSession;

public class GameManager {

    // Debug shortcuts for Levels 2 and 3.

    private static final boolean DEBUG_LEVEL_SELECT =
        false;

    // Compatibility with older classes.

    public enum State {

        MAIN_MENU,
        PLAYING,
        PAUSED,
        LEVEL_COMPLETE,
        GAME_OVER,
        VICTORY
    }

    // =========================
    // MAIN COMPONENTS
    // =========================

    private final GameSession session;
    private final GameHUD hud;

    private final AuthService authService;
    private final ProgressService progressService;

    private final HybridAccountService accounts;

    private final MenuRenderer menu;

    // =========================
    // STATE PATTERN
    // =========================

    private GameState currentState;
    private GameState pendingState;

    private final Command pauseCommand;

    // =========================
    // ACCOUNT DATA
    // =========================

    private String username;

    private Progress progress =
        new Progress(0, false);

    private Progress desiredProgress =
        new Progress(0, false);

    private boolean saveInFlight;

    private String saveError = "";
    private String menuMessage = "";

    private int accountGeneration;

    // =========================
    // STAGE DATA
    // =========================

    private int stageIndex;

    private int startingLives =
        PlayerStats.MAX_LIVES;

    private boolean debugRun;

    private boolean gameOverPending;
    private boolean hiddenTreasurePending;

    // =========================
    // OBSERVER LISTENERS
    // =========================

    private final PlayerStats.Listener statsListener =
        this::onStatsChanged;

    private final PlayerStats.EventListener eventListener =
        this::onPlayerEvent;

    // =========================
    // CONSTRUCTOR
    // =========================

    public GameManager(
        GameSession session,
        GameHUD hud,
        HybridAccountService accounts
    ) {

        this.session = session;
        this.hud = hud;

        this.accounts = accounts;

        this.authService = accounts;
        this.progressService = accounts;

        menu = new MenuRenderer(
            session.getAudio()
        );

        pauseCommand = new PauseCommand(
            this::togglePause
        );

        resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
    }

    // =========================
    // STATE TRANSITIONS
    // =========================

    public void changeState(
        GameState nextState
    ) {

        if (pendingState == null) {

            pendingState = nextState;
        }
    }

    private boolean applyPendingState() {

        if (pendingState == null) {

            return false;
        }

        GameState next =
            pendingState;

        pendingState = null;

        if (currentState != null) {

            currentState.exit();
        }

        menu.clear();

        currentState = next;

        currentState.enter();

        currentState.resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        return true;
    }

    public boolean isCurrent(
        GameState state
    ) {

        return currentState == state

            && pendingState == null;
    }

    public void update(float delta) {

        if (applyPendingState()) {

            return;
        }

        if (currentState == null) {

            return;
        }

        currentState.handleInput(delta);

        if (applyPendingState()) {

            return;
        }

        currentState.update(delta);

        if (applyPendingState()) {

            return;
        }

        menu.update(delta);
    }

    public void render() {

        if (currentState != null) {

            currentState.render();
        }
    }

    // =========================
    // LOGIN STATE
    // =========================

    public void showLogin(String message) {

        if (pendingState != null) {

            return;
        }

        clearStage();

        accountGeneration++;

        username = null;

        progress =
            new Progress(0, false);

        desiredProgress = progress;

        saveInFlight = false;

        saveError = "";
        menuMessage = "";

        debugRun = false;

        changeState(
            new LoginState(
                this,
                message
            )
        );
    }

    // =========================
    // REGISTER STATE
    // =========================

    public void showRegister() {

        changeState(
            new RegisterState(this)
        );
    }

    // =========================
    // ACCEPT LOGIN SESSION
    // =========================

    public void acceptAccount(
        String username,
        Progress progress
    ) {

        accountGeneration++;

        this.username = username;

        this.progress = progress;

        desiredProgress = progress;

        saveInFlight = false;

        saveError = "";
        menuMessage = "";

        showMenu();
    }

    // =========================
    // LOGOUT
    // =========================

    public void logout() {

        if (hasUnsavedProgress()) {

            menuMessage =
                "Gagal menyimpan progress lokal. Tekan S.";

            return;
        }

        accounts.reset();

        showLogin(
            "Logged out successfully."
        );
    }

    // =========================
    // EXIT APPLICATION
    // =========================

    public void requestExit() {

        if (hasUnsavedProgress()) {

            menuMessage =
                "Progress not saved. Press S to retry.";

            return;
        }

        Gdx.app.exit();
    }

    // =========================
    // MAIN MENU
    // =========================

    public void showMenu() {

        if (pendingState != null) {

            return;
        }

        clearStage();

        debugRun = false;

        menuMessage = "";

        changeState(
            new MenuState(this)
        );
    }

    // =========================
    // CONTINUE GAME
    // =========================

    public boolean canContinue() {

        return username != null

            && progress.canContinue()

            && Level.isReady(
            progress.completedStages()
        );
    }

    public void startNewGame() {

        beginStage(
            0,
            PlayerStats.MAX_LIVES,
            false
        );
    }

    public void continueGame() {

        if (!canContinue()) {

            menuMessage =
                "Continue is not available.";

            return;
        }

        beginStage(
            progress.completedStages(),
            PlayerStats.MAX_LIVES,
            false
        );
    }

    // =========================
    // DEBUG LEVEL SELECT
    // =========================

    public void debugLevelTwo() {

        if (!DEBUG_LEVEL_SELECT

            || !(currentState instanceof MenuState)) {

            return;
        }

        beginStage(
            1,
            PlayerStats.MAX_LIVES,
            true
        );
    }

    public void debugLevelThree() {

        if (!DEBUG_LEVEL_SELECT

            || !(currentState instanceof MenuState)) {

            return;
        }

        beginStage(
            2,
            PlayerStats.MAX_LIVES,
            true
        );
    }

    // =========================
    // BEGIN STAGE
    // =========================

    private void beginStage(
        int index,
        int lives,
        boolean debug
    ) {

        if (pendingState != null) {

            return;
        }

        if (username == null) {

            showLogin(
                "Please login first."
            );

            return;
        }

        if (!Level.isReady(index)) {

            menuMessage =
                "Stage is not available.";

            return;
        }

        clearStage();

        stageIndex = index;

        startingLives = lives;

        debugRun = debug;

        menuMessage = "";

        changeState(
            new LoadingState(this)
        );
    }

    // =========================
    // LOAD STAGE
    // =========================

    public void loadPendingStage() {

        try {

            session.loadStage(
                stageIndex,
                startingLives,
                stageIndex == 1
            );

            PlayerStats stats =
                session.getStats();

            hud.setMapSize(
                session.getWorldWidth(),
                session.getWorldHeight()
            );

            hud.setStats(stats);

            gameOverPending = false;

            hiddenTreasurePending = false;

            stats.addListener(
                statsListener
            );

            stats.addEventListener(
                eventListener
            );

            changeState(
                new PlayingState(this)
            );

        } catch (RuntimeException exception) {

            Gdx.app.error(
                "GameManager",
                "Stage loading failed",
                exception
            );

            showMenu();

            menuMessage =
                "Failed to load stage. Check the log.";
        }
    }

    // =========================
    // RETRY STAGE
    // =========================

    public void retryStage() {

        beginStage(
            stageIndex,
            PlayerStats.MAX_LIVES,
            debugRun
        );
    }

    // =========================
    // NEXT LEVEL
    // =========================

    public void nextLevel() {

        if (pendingState != null

            || !session.hasStage()

            || !session.getStats()
            .isStageCompleted()) {

            return;
        }

        int nextStageIndex =
            stageIndex + 1;

        if (nextStageIndex
            >= Level.getStageCount()) {

            return;
        }

        if (!Level.isReady(nextStageIndex)) {

            menuMessage =
                "Next stage is not available.";

            return;
        }

        // No need to wait for server synchronization.

        int nextLives =
            session.getStats().getLives();

        // Level 3 starts with full health.

        if (nextStageIndex == 2) {

            nextLives =
                PlayerStats.MAX_LIVES;
        }

        beginStage(
            nextStageIndex,
            nextLives,
            debugRun
        );
    }

    // =========================
    // PAUSE COMMAND
    // =========================

    private void togglePause() {

        if (currentState instanceof PlayingState) {

            changeState(
                new PausedState(this)
            );

        } else if (
            currentState instanceof PausedState
        ) {

            resumeGame();
        }
    }

    public void handlePauseInput() {

        InputHandler.handlePause(
            pauseCommand
        );
    }

    public void resumeGame() {

        if (currentState instanceof PausedState) {

            changeState(
                new PlayingState(this)
            );
        }
    }

    // =========================
    // OBSERVER EVENTS
    // =========================

    private void onStatsChanged(
        PlayerStats stats
    ) {

        if (stats.isDead()) {

            gameOverPending = true;
        }
    }

    private void onPlayerEvent(
        PlayerStats stats,
        PlayerStats.Event event
    ) {

        if (event ==
            PlayerStats.Event.SECRET_COLLECTIBLE_ACQUIRED) {

            hiddenTreasurePending = true;
        }
    }

    // =========================
    // GAMEPLAY UPDATE
    // =========================

    public void updateGameplay(float delta) {

        if (!session.hasStage()) {

            return;
        }

        hud.update(delta);

        boolean completed =
            session.update(delta);

        // Save Hidden Treasure locally.

        if (hiddenTreasurePending) {

            hiddenTreasurePending = false;

            if (!debugRun) {

                desiredProgress = mergeProgress(
                    desiredProgress,

                    new Progress(
                        progress.completedStages(),
                        true
                    )
                );
            }
        }

        // Game Over has priority.

        if (gameOverPending) {

            persistProgress();

            changeState(
                new GameOverState(this)
            );

            return;
        }

        if (completed) {

            completeLevel();

        } else if (saveError.isEmpty()) {

            persistProgress();
        }
    }

    // =========================
    // COMPLETE STAGE
    // =========================

    private void completeLevel() {

        // Debug mode never saves progress.

        if (!debugRun) {

            desiredProgress = mergeProgress(
                desiredProgress,

                new Progress(
                    stageIndex + 1,
                    desiredProgress.hiddenTreasure()
                )
            );

            persistProgress();
        }

        menuMessage = "";

        // Level 3 leads directly to Victory.

        if (stageIndex + 1
            >= Level.getStageCount()) {

            changeState(
                new VictoryState(this)
            );

        } else {

            changeState(
                new LevelCompleteState(this)
            );
        }
    }

    // =========================
    // GAMEPLAY RENDER
    // =========================

    public void renderGameplay() {

        if (!session.hasStage()) {

            return;
        }

        session.render();

        hud.renderPlaying(
            stageIndex + 1,

            session.getInteractionMessage()
        );
    }

    // =========================
    // MERGE PROGRESS
    // =========================

    private Progress mergeProgress(
        Progress first,
        Progress second
    ) {

        return new Progress(

            Math.max(
                first.completedStages(),
                second.completedStages()
            ),

            first.hiddenTreasure()

                || second.hiddenTreasure()
        );
    }

    private boolean hasUnsavedProgress() {

        return saveInFlight

            || !desiredProgress.equals(progress);
    }

    // =========================
    // RETRY SAVE AND SYNC
    // =========================

    public void retrySave() {

        saveError = "";

        menuMessage = "";

        persistProgress();

        accounts.retrySync();
    }

    // =========================
    // PERSIST PROGRESS
    // =========================

    private void persistProgress() {

        if (username == null

            || saveInFlight

            || desiredProgress.equals(progress)) {

            return;
        }

        saveInFlight = true;

        saveError = "";

        String account =
            username;

        int generation =
            accountGeneration;

        Progress requested =
            desiredProgress;

        progressService.save(
            account,
            requested,

            (saved, error) -> {

                // Ignore old session callbacks.

                if (generation
                    != accountGeneration) {

                    return;
                }

                saveInFlight = false;

                if (error != null) {

                    saveError =
                        error + ". Press S to retry.";

                    return;
                }

                if (saved == null

                    || saved.completedStages()
                    < requested.completedStages()

                    || (requested.hiddenTreasure()
                    && !saved.hiddenTreasure())) {

                    saveError =
                        "Incomplete save. Press S to retry.";

                    return;
                }

                progress = mergeProgress(
                    progress,
                    saved
                );

                desiredProgress = mergeProgress(
                    desiredProgress,
                    progress
                );

                saveError = "";

                menuMessage = "";

                if (!desiredProgress.equals(progress)) {

                    persistProgress();
                }
            }
        );
    }

    // =========================
    // SAVE STATUS
    // =========================

    public String getSaveStatus() {

        if (!saveError.isEmpty()) {

            return saveError;
        }

        if (saveInFlight) {

            return "Saving progress...";
        }

        if (debugRun) {

            return "Debug mode: progress is not saved.";
        }

        if (hasUnsavedProgress()) {

            return "Progress not saved. Press S.";
        }

        return accounts.getSaveStatus();
    }

    // =========================
    // AUDIO SYSTEM
    // =========================

    public AudioManager getAudio() {

        return session.getAudio();
    }

    public void playMenuMusic() {

        getAudio().playMusic(
            "menu"
        );

        getAudio().setMusicPaused(
            false
        );
    }

    public void playStageMusic() {

        getAudio().playMusic(
            "level" + (stageIndex + 1)
        );

        getAudio().setMusicPaused(
            false
        );
    }

    // =========================
    // ACCOUNT SERVICE GETTERS
    // =========================

    public HybridAccountService getAccounts() {

        return accounts;
    }

    public AccountSession getAccountSession() {

        return accounts.getSession();
    }

    public AuthService getAuthService() {

        return authService;
    }

    public ProgressService getProgressService() {

        return progressService;
    }

    // =========================
    // GENERAL GETTERS
    // =========================

    public MenuRenderer getMenu() {

        return menu;
    }

    public String getUsername() {

        return username;
    }

    public Progress getProgress() {

        return progress;
    }

    public String getMenuMessage() {

        return menuMessage;
    }

    public int getStageIndex() {

        return stageIndex;
    }

    public GameSession getSession() {

        return session;
    }

    public GameState getCurrentState() {

        return currentState;
    }

    // =========================
    // WINDOW RESIZE
    // =========================

    public void resize(
        int width,
        int height
    ) {

        menu.resize(
            width,
            height
        );

        session.resize(
            width,
            height
        );

        hud.resize(
            width,
            height
        );

        if (currentState != null) {

            currentState.resize(
                width,
                height
            );
        }
    }

    // =========================
    // STAGE CLEANUP
    // =========================

    private void clearStage() {

        hud.setStats(null);

        PlayerStats stats =
            session.getStats();

        if (stats != null) {

            stats.removeListener(
                statsListener
            );

            stats.removeEventListener(
                eventListener
            );
        }

        session.clearStage();

        gameOverPending = false;

        hiddenTreasurePending = false;
    }

    // =========================
    // APPLICATION CLEANUP
    // =========================

    public void dispose() {

        accountGeneration++;

        accounts.dispose();

        if (currentState != null) {

            currentState.exit();

            currentState = null;
        }

        pendingState = null;

        menu.dispose();

        clearStage();

        session.dispose();

        hud.dispose();
    }
}
