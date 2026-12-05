package com.uiescape.frontend.state;

public interface GameState {

    default void enter() {
    }

    default void exit() {
    }

    default void handleInput(float delta) {
    }

    default void update(float delta) {
    }

    void render();

    default void resize(int width, int height) {
    }
}
