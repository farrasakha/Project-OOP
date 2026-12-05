package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.uiescape.frontend.ui.MenuRenderer;
import com.uiescape.frontend.ui.PixelButton;

public class MenuState implements GameState {

    private final GameManager manager;

    private PixelButton continueButton;
    private PixelButton exitButton;

    private Label progressLabel;
    private Label achievementLabel;
    private Label statusLabel;

    public MenuState(GameManager manager) {
        this.manager = manager;
    }

    @Override
    public void enter() {

        manager.playMenuMusic();

        MenuRenderer ui = manager.getMenu();

        ui.activate();

        ui.label(
            "UI ESCAPE",
            340, 575,
            600, 100,
            2.2f,
            Color.GOLD
        );

        ui.label(
            "Welcome, " + manager.getUsername(),
            340, 520,
            600, 50,
            1f,
            Color.WHITE
        );

        ui.button(
            "button_start",
            "START",
            450, 400,
            380, 110,
            manager::startNewGame
        );

        continueButton = ui.button(
            "button_continue",
            "CONTINUE",
            450, 285,
            380, 110,
            manager::continueGame
        );

        exitButton = ui.button(
            "button_exit",
            "EXIT",
            450, 170,
            380, 110,
            manager::requestExit
        );

        progressLabel = ui.label(
            "",
            340, 125,
            600, 40,
            0.8f,
            Color.WHITE
        );

        achievementLabel = ui.label(
            "",
            340, 85,
            600, 40,
            0.8f,
            Color.GOLD
        );

        statusLabel = ui.label(
            "",
            350, 30,
            580, 45,
            0.65f,
            Color.WHITE
        );

        ui.button(
            "button_logout",
            "LOGOUT",
            30, 25,
            180, 60,
            manager::logout
        );

        refresh();
    }

    private void refresh() {

        boolean canContinue =
            manager.canContinue();

        continueButton.setVisible(canContinue);
        continueButton.setDisabled(!canContinue);

        exitButton.setY(
            canContinue ? 170f : 285f
        );

        progressLabel.setText(
            "Completed stages: "
                + manager.getProgress()
                .completedStages()
                + "/2"
        );

        achievementLabel.setText(
            manager.getProgress().hiddenTreasure()
                ? "Hidden Treasure: Unlocked"
                : "Hidden Treasure: Locked"
        );

        String message =
            manager.getMenuMessage();

        statusLabel.setText(
            message.isEmpty()
                ? manager.getSaveStatus()
                : message
        );
    }

    @Override
    public void handleInput(float delta) {

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.ENTER
        )) {

            manager.startNewGame();

        } else if (Gdx.input.isKeyJustPressed(
            Input.Keys.C
        )) {

            if (manager.canContinue()) {
                manager.continueGame();
            }

        } else if (Gdx.input.isKeyJustPressed(
            Input.Keys.L
        )) {

            manager.logout();

        } else if (Gdx.input.isKeyJustPressed(
            Input.Keys.S
        )) {

            manager.retrySave();

        } else if (Gdx.input.isKeyJustPressed(
            Input.Keys.ESCAPE
        )) {

            manager.requestExit();

        } else if (Gdx.input.isKeyJustPressed(
            Input.Keys.F2
        )) {

            manager.debugLevelTwo();
        }
    }

    @Override
    public void update(float delta) {

        refresh();
    }

    @Override
    public void render() {

        manager.getMenu().render(
            MenuRenderer.Mode.MENU,
            0f
        );
    }
}
