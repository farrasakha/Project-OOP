package com.uiescape.frontend.state;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;

import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class LevelCompleteState extends UiState {

    private float elapsed;

    private Label statusLabel;

    public LevelCompleteState(GameManager manager) {

        super(manager);
    }

    @Override
    public void enter() {

        elapsed = 0f;

        manager.getAudio().setMusicPaused(true);

        super.enter();
    }

    @Override
    protected void build() {

        label(
            "STAGE "
                + (manager.getStageIndex() + 1)
                + " SELESAI!",
            100, 294,
            440, 45,
            1.9f,
            Color.WHITE
        );

        button(
            "next_level",
            "NEXT LEVEL",
            150, 221,
            160, 53,
            manager::nextLevel
        );

        button(
            "main_menu",
            "MAIN MENU",
            330, 221,
            160, 53,
            manager::showMenu
        );

        statusLabel = label(
            manager.getSaveStatus(),
            130, 190,
            380, 25,
            0.9f,
            Color.WHITE
        );
    }

    @Override
    public void handleInput(float delta) {

        if (pressed(Input.Keys.ENTER)) {

            manager.nextLevel();

        } else if (pressed(Input.Keys.M)) {

            manager.showMenu();

        } else if (pressed(Input.Keys.S)) {

            manager.retrySave();
        }
    }

    @Override
    public void update(float delta) {

        super.update(delta);

        elapsed += delta;

        String message = manager.getMenuMessage();

        statusLabel.setText(
            message.isEmpty()
                ? manager.getSaveStatus()
                : message
        );
    }

    @Override
    protected void renderBackground() {

        manager.getMenuRenderer().renderTravel(
            stage.getViewport(),
            elapsed + 5f
        );
    }
}
