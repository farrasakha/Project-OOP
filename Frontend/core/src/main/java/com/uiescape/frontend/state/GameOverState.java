package com.uiescape.frontend.state;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;

import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class GameOverState extends UiState {

    private Label statusLabel;

    public GameOverState(GameManager manager) {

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
            "GAME OVER",
            165, 235,
            310, 45,
            2f,
            Color.SALMON
        );

        button(
            "retry",
            "RETRY",
            240, 165,
            160, 53,
            manager::retryStage
        );

        button(
            "main_menu",
            "MAIN MENU",
            240, 105,
            160, 53,
            manager::showMenu
        );

        statusLabel = label(
            "",
            175, 72,
            290, 25,
            0.8f,
            Color.WHITE
        );
    }

    @Override
    public void handleInput(float delta) {

        if (pressed(Input.Keys.ENTER)) {

            manager.retryStage();

        } else if (pressed(Input.Keys.ESCAPE)) {

            manager.showMenu();

        } else if (pressed(Input.Keys.S)) {

            manager.retrySave();
        }
    }

    @Override
    public void update(float delta) {

        super.update(delta);

        statusLabel.setText(
            manager.getSaveStatus()
        );
    }

    @Override
    protected void renderBackground() {

        manager.renderGameplay();

        manager.getMenuRenderer()
            .renderOverlay(stage.getViewport());
    }
}
