package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.uiescape.frontend.ui.MenuRenderer;

public class GameOverState implements GameState {

    private final GameManager manager;

    private Label statusLabel;

    public GameOverState(GameManager manager) {
        this.manager = manager;
    }

    @Override
    public void enter() {

        manager.getAudio().setMusicPaused(true);

        MenuRenderer ui = manager.getMenu();

        ui.activate();

        ui.label(
            "GAME OVER",
            350, 490,
            580, 100,
            2f,
            Color.SALMON
        );

        ui.button(
            "button_retry",
            "RETRY",
            450, 350,
            380, 110,
            manager::retryStage
        );

        ui.button(
            "button_main_menu",
            "MAIN MENU",
            450, 220,
            380, 110,
            manager::showMenu
        );

        statusLabel = ui.label(
            "",
            350, 125,
            580, 65,
            0.75f,
            Color.WHITE
        );
    }

    @Override
    public void handleInput(float delta) {

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.ENTER
        )) {

            manager.retryStage();

        } else if (Gdx.input.isKeyJustPressed(
            Input.Keys.ESCAPE
        )) {

            manager.showMenu();

        } else if (Gdx.input.isKeyJustPressed(
            Input.Keys.S
        )) {

            manager.retrySave();
        }
    }

    @Override
    public void update(float delta) {

        statusLabel.setText(
            manager.getSaveStatus()
        );
    }

    @Override
    public void render() {

        manager.renderGameplay();

        manager.getMenu().render(
            MenuRenderer.Mode.OVERLAY,
            0f
        );
    }
}
