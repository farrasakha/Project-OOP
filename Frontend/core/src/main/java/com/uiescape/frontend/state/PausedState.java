package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;

import com.uiescape.frontend.ui.MenuRenderer;

public class PausedState implements GameState {

    private final GameManager manager;

    public PausedState(GameManager manager) {
        this.manager = manager;
    }

    @Override
    public void enter() {

        manager.getAudio().setMusicPaused(true);

        MenuRenderer ui = manager.getMenu();

        ui.activate();

        ui.label(
            "PAUSED",
            350, 515,
            580, 90,
            2f,
            Color.GOLD
        );

        ui.button(
            "button_resume",
            "RESUME",
            450, 365,
            380, 115,
            manager::resumeGame
        );

        ui.button(
            "button_main_menu",
            "MAIN MENU",
            450, 220,
            380, 115,
            manager::showMenu
        );

        ui.label(
            "P / ESC - Resume",
            350, 135,
            580, 50,
            0.85f,
            Color.WHITE
        );
    }

    @Override
    public void handleInput(float delta) {

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.M
        )) {

            manager.showMenu();

        } else {

            manager.handlePauseInput();
        }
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
