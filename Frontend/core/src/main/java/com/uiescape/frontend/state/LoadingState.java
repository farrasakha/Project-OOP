package com.uiescape.frontend.state;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.uiescape.frontend.ui.MenuRenderer;

public class LoadingState implements GameState {

    private static final float MIN_DURATION = 1.5f;

    private final GameManager manager;

    private float elapsed;

    private boolean loadingStarted;

    private Label loadingLabel;

    public LoadingState(GameManager manager) {
        this.manager = manager;
    }

    @Override
    public void enter() {

        elapsed = 0f;
        loadingStarted = false;

        manager.getAudio().setMusicPaused(true);

        MenuRenderer ui = manager.getMenu();

        ui.label(
            "LOADING",
            340, 525,
            600, 100,
            2f,
            Color.NAVY
        );

        loadingLabel = ui.label(
            "",
            340, 440,
            600, 70,
            1f,
            Color.NAVY
        );
    }

    @Override
    public void update(float delta) {

        elapsed += delta;

        int dots =
            ((int) (elapsed * 4f)) % 4;

        loadingLabel.setText(
            "Preparing Stage "
                + (manager.getStageIndex() + 1)
                + ".".repeat(dots)
        );

        if (elapsed >= MIN_DURATION
            && !loadingStarted) {

            loadingStarted = true;

            manager.loadPendingStage();
        }
    }

    @Override
    public void render() {

        manager.getMenu().render(
            MenuRenderer.Mode.JOURNEY,
            elapsed
        );
    }
}
