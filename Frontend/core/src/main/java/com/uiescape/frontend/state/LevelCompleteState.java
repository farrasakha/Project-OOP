package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.uiescape.frontend.ui.MenuRenderer;

public class LevelCompleteState implements GameState {

    private final GameManager manager;

    private float elapsed;

    private Label statusLabel;

    public LevelCompleteState(GameManager manager) {
        this.manager = manager;
    }

    @Override
    public void enter() {

        elapsed = 0f;

        manager.getAudio().setMusicPaused(true);

        MenuRenderer ui = manager.getMenu();

        ui.activate();

        ui.label(
            "STAGE "
                + (manager.getStageIndex() + 1)
                + " COMPLETE!",
            290, 580,
            700, 95,
            2f,
            Color.NAVY
        );

        ui.button(
            "button_next_level",
            "NEXT LEVEL",
            280, 410,
            340, 105,
            manager::nextLevel
        );

        ui.button(
            "button_main_menu",
            "MAIN MENU",
            660, 410,
            340, 105,
            manager::showMenu
        );

        statusLabel = ui.label(
            "",
            290, 525,
            700, 50,
            0.8f,
            Color.NAVY
        );
    }

    @Override
    public void handleInput(float delta) {

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.ENTER
        )) {

            manager.nextLevel();

        } else if (Gdx.input.isKeyJustPressed(
            Input.Keys.M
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

        elapsed += delta;

        String message =
            manager.getMenuMessage();

        statusLabel.setText(
            message.isEmpty()
                ? manager.getSaveStatus()
                : message
        );
    }

    @Override
    public void render() {

        manager.getMenu().render(
            MenuRenderer.Mode.JOURNEY,
            elapsed
        );
    }
}
