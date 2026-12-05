package com.uiescape.frontend.input;

public class InteractCommand implements Command {

    private final Runnable action;

    public InteractCommand(Runnable action) {

        this.action = action;
    }

    @Override
    public void execute(float delta) {

        action.run();
    }
}
