package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;

public class PlayingState implements GameState {

    private final GameManager manager;

    public PlayingState(GameManager manager) {

        this.manager = manager;
    }

    @Override
    public void enter() {

        Gdx.input.setInputProcessor(null);

        manager.playStageMusic();
    }

    @Override
    public void handleInput(float delta) {

        manager.handlePauseInput();
    }

    @Override
    public void update(float delta) {

        manager.updateGameplay(delta);
    }

    @Override
    public void render() {

        manager.renderGameplay();
    }
}
