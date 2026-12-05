package com.uiescape.frontend.input;

import com.uiescape.frontend.player.PlayerStats;
import com.uiescape.frontend.player.WeaponType;

import java.util.ArrayList;
import java.util.List;

public class CommandTest {
    private static int passed = 0;

    public static void main(String[] args) {
        testShootCommand();
        testInteractCommand();
        testSwitchWeaponCommand();
        testPauseCommand();
        testCommandPolymorphism();

        System.out.println("\nAll command tests passed: " + passed);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAIL: " + message);
        }

        passed++;
        System.out.println("PASS: " + message);
    }

    // =========================
    // SHOOT COMMAND
    // =========================

    private static void testShootCommand() {
        int[] executions = {0};
        Command command = new ShootCommand(() -> executions[0]++);

        check(
            executions[0] == 0,
            "Shoot command does not execute automatically"
        );

        command.execute(0.016f);

        check(
            executions[0] == 1,
            "Shoot command executes callback"
        );

        command.execute(0.016f);

        check(
            executions[0] == 2,
            "Shoot command can be reused"
        );
    }

    // =========================
    // INTERACT COMMAND
    // =========================

    private static void testInteractCommand() {
        boolean[] interacted = {false};
        Command command = new InteractCommand(() -> interacted[0] = true);

        check(
            !interacted[0],
            "Interaction initially inactive"
        );

        command.execute(0f);

        check(
            interacted[0],
            "Interact command executes callback"
        );
    }

    // =========================
    // SWITCH WEAPON COMMAND
    // =========================

    private static void testSwitchWeaponCommand() {
        PlayerStats stats =
            new PlayerStats(3);

        Command command =
            new SwitchWeaponCommand(stats);

        command.execute(0f);

        check(
            stats.getActiveWeapon()
                == WeaponType.NONE,
            "Cannot switch without weapons"
        );

        stats.unlockBananaWeapon();
        command.execute(0f);

        check(
            stats.getActiveWeapon()
                == WeaponType.BANANA,
            "Cannot switch with banana only"
        );

        stats.unlockNutWeapon();
        List<PlayerStats.Event> events = new ArrayList<>();

        stats.addEventListener(
            (changedStats, event) -> events.add(event)
        );

        command.execute(0f);

        check(
            stats.getActiveWeapon() == WeaponType.ACORN,
            "Switch command activates acorn"
        );

        check(
            events.equals(
                List.of(
                    PlayerStats.Event.WEAPON_SWITCHED
                )
            ),
            "Switch command emits observer event"
        );

        command.execute(0f);

        check(
            stats.getActiveWeapon()
                == WeaponType.BANANA,
            "Switch command activates banana again"
        );

        stats.takeDamage(3);
        events.clear();
        command.execute(0f);

        check(
            stats.getActiveWeapon()
                == WeaponType.BANANA,
            "Dead player cannot switch weapon"
        );

        check(
            events.isEmpty(),
            "Rejected switch emits no event"
        );
    }

    // =========================
    // PAUSE COMMAND
    // =========================

    private static void testPauseCommand() {
        boolean[] paused = {false};

        Command command =
            new PauseCommand(
                () -> paused[0] = !paused[0]
            );

        check(
            !paused[0],
            "Game initially unpaused"
        );

        command.execute(0f);

        check(
            paused[0],
            "Pause command executes pause callback"
        );

        command.execute(0f);

        check(
            !paused[0],
            "Pause command executes resume callback"
        );
    }

    // =========================
    // POLYMORPHISM
    // =========================

    private static void testCommandPolymorphism() {
        List<String> actions = new ArrayList<>();
        Command[] commands = {
            new ShootCommand(
                () -> actions.add("SHOOT")
            ),

            new InteractCommand(
                () -> actions.add("INTERACT")
            ),

            new PauseCommand(
                () -> actions.add("PAUSE")
            )
        };

        for (Command command : commands) {
            command.execute(0f);
        }

        check(
            actions.equals(
                List.of(
                    "SHOOT",
                    "INTERACT",
                    "PAUSE"
                )
            ),
            "Different commands execute through one interface"
        );
    }
}
