package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;

import com.uiescape.frontend.GameHUD;

import com.uiescape.frontend.gameplay.GameSession;

import com.uiescape.frontend.level.Level;

import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.audio.AudioManager;

import com.uiescape.frontend.input.Command;
import com.uiescape.frontend.input.InputHandler;
import com.uiescape.frontend.input.PauseCommand;

import com.uiescape.frontend.service.AuthService;
import com.uiescape.frontend.service.ProgressService;
import com.uiescape.frontend.service.ProgressService.Progress;

import com.uiescape.frontend.ui.MenuAssets;
import com.uiescape.frontend.ui.MenuRenderer;

public class GameManager {

    private static final boolean DEBUG_LEVEL_SELECT =
        false;

    private final GameSession session;
    private final GameHUD hud;

    private final AuthService authService;
    private final ProgressService progressService;

    private final MenuAssets menuAssets;
    private final MenuRenderer menuRenderer;

    private GameState currentState;
    private GameState pendingState;

    private final Command pauseCommand;

    // Account data.

    private String username;

    private Progress progress =
        new Progress(0, false);

    private Progress desiredProgress =
        progress;

    private boolean saveInFlight;

    private String saveError = "";
    private String menuMessage = "";

    private int accountGeneration;

    // Stage data.

    private int stageIndex;

    private int startingLives =
        PlayerStats.MAX_LIVES;

    private boolean debugRun;

    private boolean gameOverPending;

    private boolean hiddenTreasurePending;

    // Observer listeners.

    private final PlayerStats.Listener statsListener =
        this::onStatsChanged;

    private final PlayerStats.EventListener eventListener =
        this::onPlayerEvent;

    public GameManager(
        GameSession session,
        GameHUD hud,
        AuthService authService,
        ProgressService progressService
    ) {

        this.session = session;
        this.hud = hud;

        this.authService = authService;
        this.progressService = progressService;

        menuAssets = new MenuAssets();

        menuRenderer = new MenuRenderer(
            menuAssets
        );

        pauseCommand = new PauseCommand(
            this::togglePause
        );
    }

    // =========================
    // STATE PATTERN
    // =========================

    public void changeState(GameState next) {

        if (pendingState == null) {

            pendingState = next;
        }
    }

    private boolean applyPendingState() {

        if (pendingState == null) {

            return false;
        }

        GameState next = pendingState;

        pendingState = null;

        if (currentState != null) {

            currentState.exit();
        }

        currentState = next;

        currentState.enter();

        currentState.resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        return true;
    }

    public boolean isCurrent(GameState state) {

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

        applyPendingState();
    }

    public void render() {

        if (currentState != null) {

            currentState.render();
        }
    }

    // =========================
    // AUTHENTICATION
    // =========================

    public void showLogin(String message) {

        if (pendingState != null) {
            return;
        }

        clearStage();

        accountGeneration++;

        username = null;

        progress = new Progress(0, false);

        desiredProgress = progress;

        saveInFlight = false;

        saveError = "";
        menuMessage = "";

        debugRun = false;

        changeState(
            new LoginState(this, message)
        );
    }

    public void showRegister() {

        getAudio().playSfx("click");

        changeState(
            new RegisterState(this)
        );
    }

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

    public void logout() {

        if (hasUnsavedProgress()) {

            menuMessage =
                "Retry saving progress before logout. Press S.";

            return;
        }

        showLogin("Logged out successfully.");
    }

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

    public boolean canContinue() {

        return username != null

            && progress.canContinue(
            Level.getStageCount()
        )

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

            return;
        }

        beginStage(
            progress.completedStages(),
            PlayerStats.MAX_LIVES,
            false
        );
    }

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

    // =========================
    // STAGE LOADING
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

            showLogin("Please login first.");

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

    public void loadPendingStage() {

        try {

            session.loadStage(
                stageIndex,
                startingLives,
                stageIndex >= 1
            );

            PlayerStats stats = session.getStats();

            hud.setStats(stats);

            gameOverPending = false;

            hiddenTreasurePending = false;

            stats.addListener(statsListener);

            stats.addEventListener(eventListener);

            changeState(
                new PlayingState(this)
            );

        } catch (RuntimeException e) {

            Gdx.app.error(
                "GameManager",
                "Stage loading failed",
                e
            );

            showMenu();

            menuMessage =
                "Failed to load stage. Check the log.";
        }
    }

    public void retryStage() {

        beginStage(
            stageIndex,
            PlayerStats.MAX_LIVES,
            debugRun
        );
    }

    public void nextLevel() {

        PlayerStats stats = session.getStats();

        if (stats == null
            || !stats.isStageCompleted()) {

            return;
        }

        int nextIndex = stageIndex + 1;

        if (nextIndex >= Level.getStageCount()) {

            return;
        }

        if (!debugRun
            && progress.completedStages()
            < stageIndex + 1) {

            menuMessage =
                "Save progress first. Press S to retry.";

            return;
        }

        beginStage(
            nextIndex,
            stats.getLives(),
            debugRun
        );
    }

    // =========================
    // OBSERVER PATTERN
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
    // GAMEPLAY
    // =========================

    public void updateGameplay(float delta) {

        if (!session.hasStage()) {

            return;
        }

        boolean completed =
            session.update(delta);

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

    private void completeLevel() {

        menuMessage = "";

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
    // PROGRESS STORAGE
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

    private void persistProgress() {

        if (username == null

            || saveInFlight

            || desiredProgress.equals(progress)) {

            return;
        }

        saveInFlight = true;

        saveError = "";

        String account = username;

        int generation = accountGeneration;

        Progress requested = desiredProgress;

        progressService.save(
            account,
            requested,

            (saved, error) -> {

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

    public void retrySave() {

        menuMessage = "";

        saveError = "";

        persistProgress();
    }

    public String getSaveStatus() {

        if (!saveError.isEmpty()) {

            return saveError;
        }

        if (saveInFlight) {

            return "Saving progress...";
        }

        if (hasUnsavedProgress()) {

            return "Progress not saved. Press S.";
        }

        if (debugRun) {

            return "Debug mode: progress is not saved.";
        }

        return "Progress saved.";
    }

    // =========================
    // PAUSE COMMAND
    // =========================

    public void handlePauseInput() {

        InputHandler.handlePause(
            pauseCommand
        );
    }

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

    public void resumeGame() {

        if (currentState instanceof PausedState) {

            changeState(
                new PlayingState(this)
            );
        }
    }

    // =========================
    // AUDIO
    // =========================

    public AudioManager getAudio() {

        return session.getAudio();
    }

    public void playMenuMusic() {

        getAudio().playMusic("menu");

        getAudio().setMusicPaused(false);
    }

    public void playStageMusic() {

        getAudio().playMusic(
            "level" + (stageIndex + 1)
        );

        getAudio().setMusicPaused(false);
    }

    // =========================
    // RENDERING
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

    public void resize(int width, int height) {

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
    // GETTERS
    // =========================

    public AuthService getAuthService() {

        return authService;
    }

    public ProgressService getProgressService() {

        return progressService;
    }

    public MenuAssets getMenuAssets() {

        return menuAssets;
    }

    public MenuRenderer getMenuRenderer() {

        return menuRenderer;
    }

    public GameSession getSession() {

        return session;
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

    public GameState getCurrentState() {

        return currentState;
    }

    // =========================
    // CLEANUP
    // =========================

    private void clearStage() {

        hud.setStats(null);

        PlayerStats stats = session.getStats();

        if (stats != null) {

            stats.removeListener(statsListener);

            stats.removeEventListener(eventListener);
        }

        session.clearStage();

        gameOverPending = false;

        hiddenTreasurePending = false;
    }

    public void dispose() {

        accountGeneration++;

        if (currentState != null) {

            currentState.exit();

            currentState = null;
        }

        pendingState = null;

        clearStage();

        session.dispose();

        hud.dispose();

        menuRenderer.dispose();

        menuAssets.dispose();
    }
}
