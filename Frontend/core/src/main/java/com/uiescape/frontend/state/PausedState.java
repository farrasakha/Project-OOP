package com.uiescape.frontend.state;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;

public class PausedState extends UiState {

    public PausedState(GameManager manager) {

        super(manager);
    }

    @Override
    public void enter() {

        manager.getAudio().setMusicPaused(true);

        super.enter();
    }

    @Override
    protected void build() {

        label(
            "PAUSED",
            170, 238,
            300, 42,
            2f,
            Color.GOLD
        );

        button(
            "resume",
            "RESUME",
            240, 165,
            160, 53,
            manager::resumeGame
        );

        button(
            "main_menu",
            "MAIN MENU",
            240, 100,
            160, 53,
            manager::showMenu
        );
    }

    @Override
    public void handleInput(float delta) {

        if (pressed(Input.Keys.M)) {

            manager.showMenu();

        } else {

            manager.handlePauseInput();
        }
    }

    @Override
    protected void renderBackground() {

        manager.renderGameplay();

        manager.getMenuRenderer()
            .renderOverlay(stage.getViewport());
    }
}
