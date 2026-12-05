package com.uiescape.frontend.input;

public class ShootCommand implements Command {

    private final Runnable action;

    public ShootCommand(Runnable action) {

        this.action = action;
    }

    @Override
    public void execute(float delta) {

        action.run();
    }
}
