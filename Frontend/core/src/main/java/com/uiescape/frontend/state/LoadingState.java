package com.uiescape.frontend.state;

import com.badlogic.gdx.graphics.Color;

public class LoadingState extends UiState {

    private static final float MIN_DURATION = 1f;

    private float elapsed;

    private boolean loadRequested;

    public LoadingState(GameManager manager) {

        super(manager);
    }

    @Override
    public void enter() {

        elapsed = 0f;

        loadRequested = false;

        manager.getAudio().setMusicPaused(true);

        super.enter();
    }

    @Override
    protected void build() {

        label(
            "LOADING...",
            170, 270,
            300, 45,
            2f,
            Color.WHITE
        );

        label(
            "Preparing Stage "
                + (manager.getStageIndex() + 1),
            170, 232,
            300, 30,
            1.2f,
            Color.WHITE
        );
    }

    @Override
    public void update(float delta) {

        super.update(delta);

        elapsed += delta;

        if (elapsed >= MIN_DURATION
            && !loadRequested) {

            loadRequested = true;

            manager.loadPendingStage();
        }
    }

    @Override
    protected void renderBackground() {

        manager.getMenuRenderer().renderTravel(
            stage.getViewport(),
            elapsed + 5f
        );
    }
}
