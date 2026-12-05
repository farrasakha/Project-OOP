package com.uiescape.frontend.input;

import com.uiescape.frontend.player.Player;

public class MoveCommand implements Command {

    private final Player player;

    private final float directionX;
    private final float directionY;

    public MoveCommand(
        Player player,
        float directionX,
        float directionY
    ) {

        this.player = player;

        this.directionX = directionX;
        this.directionY = directionY;
    }

    @Override
    public void execute(float delta) {

        player.move(
            directionX,
            directionY,
            delta
        );
    }
}
