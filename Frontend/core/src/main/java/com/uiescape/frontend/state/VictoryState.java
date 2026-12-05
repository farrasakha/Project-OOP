package com.uiescape.frontend.state;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;

import com.badlogic.gdx.scenes.scene2d.ui.Label;

public class VictoryState extends UiState {

    private Label statusLabel;

    public VictoryState(GameManager manager) {

        super(manager);
    }

    @Override
    public void enter() {

        manager.playMenuMusic();

        manager.getAudio().playSfx("victory");

        super.enter();
    }

    @Override
    protected void build() {

        label(
            "VICTORY!",
            155, 245,
            330, 50,
            2.4f,
            Color.GOLD
        );

        label(
            "You escaped UI!",
            155, 210,
            330, 30,
            1.2f,
            Color.WHITE
        );

        label(
            "Congratulations, "
                + manager.getUsername() + "!",
            155, 175,
            330, 30,
            0.95f,
            Color.WHITE
        );

        label(
            manager.getSession().getStats() != null
                && manager.getSession()
                .getStats().hasSecretCollectible()
                ? "Hidden Treasure found!"
                : "All stages completed!",
            155, 143,
            330, 27,
            0.9f,
            Color.GOLD
        );

        button(
            "main_menu",
            "MAIN MENU",
            240, 80,
            160, 53,
            manager::showMenu
        );

        statusLabel = label(
            "",
            140, 35,
            360, 30,
            0.85f,
            Color.WHITE
        );
    }

    @Override
    public void handleInput(float delta) {

        if (pressed(Input.Keys.ENTER)
            || pressed(Input.Keys.ESCAPE)) {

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
}
