package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.uiescape.frontend.ui.MenuRenderer;

public class VictoryState implements GameState {

    private final GameManager manager;

    private Label achievementLabel;
    private Label statusLabel;

    public VictoryState(GameManager manager) {
        this.manager = manager;
    }

    @Override
    public void enter() {

        manager.playMenuMusic();

        manager.getAudio().playSfx("victory");

        MenuRenderer ui = manager.getMenu();

        ui.activate();

        ui.label(
            "VICTORY!",
            340, 530,
            600, 130,
            2.6f,
            Color.GOLD
        );

        ui.label(
            "Congratulations!",
            340, 455,
            600, 70,
            1.4f,
            Color.WHITE
        );

        ui.label(
            "You completed UI Escape!",
            340, 395,
            600, 60,
            1f,
            Color.WHITE
        );

        achievementLabel = ui.label(
            "",
            340, 320,
            600, 60,
            0.9f,
            Color.GOLD
        );

        ui.button(
            "button_main_menu",
            "MAIN MENU",
            450, 170,
            380, 115,
            manager::showMenu
        );

        statusLabel = ui.label(
            "",
            330, 65,
            620, 70,
            0.8f,
            Color.WHITE
        );
    }

    @Override
    public void handleInput(float delta) {

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.ENTER
        ) || Gdx.input.isKeyJustPressed(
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

        achievementLabel.setText(
            manager.getProgress().hiddenTreasure()
                ? "Achievement: Hidden Treasure"
                : "All stages completed!"
        );

        statusLabel.setText(
            manager.getSaveStatus()
        );
    }

    @Override
    public void render() {

        manager.getMenu().render(
            MenuRenderer.Mode.MENU,
            0f
        );
    }
}
