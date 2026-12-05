package com.uiescape.frontend.input;

public class PauseCommand implements Command {

    private final Runnable action;

    public PauseCommand(Runnable action) {

        this.action = action;
    }

    @Override
    public void execute(float delta) {

        action.run();
    }
}
