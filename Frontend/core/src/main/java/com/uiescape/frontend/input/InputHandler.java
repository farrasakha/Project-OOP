package com.uiescape.frontend.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;

public class InputHandler {

    // =========================
    // MOVEMENT COMMANDS
    // =========================

    private final Command moveUp;
    private final Command moveDown;
    private final Command moveLeft;
    private final Command moveRight;
    private final Command idle;

    // =========================
    // ACTION COMMANDS
    // =========================

    private final Command shoot;
    private final Command interact;
    private final Command switchWeapon;

    // =========================
    // CONSTRUCTOR
    // =========================

    public InputHandler(
        Player player,
        PlayerStats stats,
        Runnable shootAction,
        Runnable interactAction
    ) {

        moveUp = new MoveCommand(
            player,
            0f,
            1f
        );

        moveDown = new MoveCommand(
            player,
            0f,
            -1f
        );

        moveLeft = new MoveCommand(
            player,
            -1f,
            0f
        );

        moveRight = new MoveCommand(
            player,
            1f,
            0f
        );

        idle = new MoveCommand(
            player,
            0f,
            0f
        );

        shoot = new ShootCommand(
            shootAction
        );

        interact = new InteractCommand(
            interactAction
        );

        switchWeapon =
            new SwitchWeaponCommand(stats);
    }

    // =========================
    // MOVEMENT INPUT
    // =========================

    public void handleMovement(float delta) {

        Command command = idle;

        if (Gdx.input.isKeyPressed(
            Input.Keys.W
        )) {

            command = moveUp;

        } else if (Gdx.input.isKeyPressed(
            Input.Keys.S
        )) {

            command = moveDown;

        } else if (Gdx.input.isKeyPressed(
            Input.Keys.A
        )) {

            command = moveLeft;

        } else if (Gdx.input.isKeyPressed(
            Input.Keys.D
        )) {

            command = moveRight;
        }

        command.execute(delta);
    }

    // =========================
    // INTERACTION INPUT
    // =========================

    public void handleInteraction(float delta) {

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.E
        )) {

            interact.execute(delta);
        }
    }

    // =========================
    // COMBAT INPUT
    // =========================

    public void handleCombat(float delta) {

        // Switch active weapon.

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.Q
        )) {

            switchWeapon.execute(delta);
        }

        // Shoot active weapon.

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.SPACE
        )) {

            shoot.execute(delta);
        }
    }

    // =========================
    // PAUSE INPUT
    // =========================

    public static boolean handlePause(
        Command pauseCommand
    ) {

        boolean pressed =

            Gdx.input.isKeyJustPressed(
                Input.Keys.P
            )

                || Gdx.input.isKeyJustPressed(
                Input.Keys.ESCAPE
            );

        if (pressed) {

            pauseCommand.execute(0f);

            return true;
        }

        return false;
    }
}
