package com.uiescape.frontend.state;

import com.uiescape.frontend.Main;

public class GameManager {

    private final Main game;

    private GameState currentState;

    private GameState pendingState;

    public GameManager(Main game) {

        this.game = game;
    }

    public Main getGame() {

        return game;
    }

    public void changeState(GameState nextState) {

        if (nextState == null) {
            return;
        }

        if (nextState == currentState ||
            nextState == pendingState) {
            return;
        }

        if (pendingState != null) {

            pendingState.dispose();
        }

        pendingState = nextState;
    }

    private void applyTransition() {

        if (pendingState == null) {
            return;
        }

        GameState nextState = pendingState;

        pendingState = null;

        if (currentState != null) {

            currentState.exit();

            currentState.dispose();
        }

        currentState = nextState;

        currentState.enter();
    }

    public void update(float delta) {

        applyTransition();

        if (currentState != null) {

            currentState.update(delta);
        }

        applyTransition();
    }

    public void render() {

        if (currentState != null) {

            currentState.render();
        }
    }

    public void resize(int width, int height) {

        if (currentState != null) {

            currentState.resize(width, height);
        }
    }

    public GameState getCurrentState() {

        return currentState;
    }

    public boolean isPlaying() {

        return currentState instanceof PlayingState;
    }

    public void dispose() {

        if (currentState != null) {

            currentState.exit();

            currentState.dispose();

            currentState = null;
        }

        if (pendingState != null) {

            pendingState.dispose();

            pendingState = null;
        }
    }
}
