package com.uiescape.frontend.input;

@FunctionalInterface
public interface Command {

    void execute(float delta);
}
