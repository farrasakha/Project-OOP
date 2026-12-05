package com.uiescape.frontend.state;

public interface GameState {

    void enter();

    void update(float delta);

    void render();

    void resize(int width, int height);

    void exit();

    void dispose();
}
