package com.uiescape.frontend.state;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;

import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.uiescape.frontend.ui.PixelButton;

import com.uiescape.frontend.level.Level;

public class MenuState extends UiState {

    private PixelButton continueButton;

    private PixelButton startButton;

    private Label progressLabel;

    private Label achievementLabel;

    private Label statusLabel;

    public MenuState(GameManager manager) {

        super(manager);
    }

    @Override
    public void enter() {

        manager.playMenuMusic();

        super.enter();
    }

    @Override
    protected void build() {

        label(
            "UI ESCAPE",
            160, 278,
            320, 52,
            2.4f,
            Color.GOLD
        );

        label(
            "Welcome, " + manager.getUsername(),
            165, 252,
            310, 25,
            1f,
            Color.WHITE
        );

        startButton = button(
            "start",
            "START",
            245, 195,
            150, 50,
            manager::startNewGame
        );

        continueButton = button(
            "continue",
            "CONTINUE",
            245, 140,
            150, 50,
            manager::continueGame
        );

        button(
            "exit",
            "EXIT",
            245, 85,
            150, 50,
            manager::requestExit
        );

        progressLabel = label(
            "",
            165, 60,
            310, 20,
            0.85f,
            Color.WHITE
        );

        achievementLabel = label(
            "",
            165, 40,
            310, 20,
            0.85f,
            Color.GOLD
        );

        label(
            "L: Logout",
            165, 20,
            310, 20,
            0.75f,
            Color.LIGHT_GRAY
        );

        statusLabel = label(
            "",
            130, 0,
            380, 20,
            0.75f,
            Color.WHITE
        );

        refresh();
    }

    private void refresh() {

        boolean canContinue =
            manager.canContinue();

        continueButton.setVisible(canContinue);

        continueButton.setDisabled(!canContinue);

        startButton.setY(
            canContinue ? 195f : 166f
        );

        progressLabel.setText(
            "Completed: "
                + manager.getProgress().completedStages()
                + "/"
                + Level.getStageCount()
        );

        achievementLabel.setText(
            manager.getProgress().hiddenTreasure()
                ? "Hidden Treasure: Unlocked"
                : "Hidden Treasure: Locked"
        );

        String message = manager.getMenuMessage();

        statusLabel.setText(
            message.isEmpty()
                ? manager.getSaveStatus()
                : message
        );
    }

    @Override
    public void handleInput(float delta) {

        if (pressed(Input.Keys.ENTER)) {

            manager.startNewGame();

        } else if (pressed(Input.Keys.C)) {

            manager.continueGame();

        } else if (pressed(Input.Keys.L)) {

            manager.logout();

        } else if (pressed(Input.Keys.S)) {

            manager.retrySave();

        } else if (pressed(Input.Keys.ESCAPE)) {

            manager.requestExit();

        } else if (pressed(Input.Keys.F2)) {

            manager.debugLevelTwo();
        }
    }

    @Override
    public void update(float delta) {

        super.update(delta);

        refresh();
    }
}
