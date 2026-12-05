
package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import com.uiescape.frontend.input.Command;
import com.uiescape.frontend.input.InputHandler;
import com.uiescape.frontend.input.PauseCommand;

import com.uiescape.frontend.player.PlayerStats;

public class GameManager {

    public enum Action {

        NONE,

        START,

        RESTART,

        NEXT,

        MENU
    }

    // =========================
    // GAME STATE PATTERN
    // =========================

    public enum State {

        MAIN_MENU {

            @Override
            Action handle(GameManager manager) {

                if (pressed(Input.Keys.ENTER)) {

                    return Action.START;
                }

                return Action.NONE;
            }
        },

        PLAYING {

            @Override
            Action handle(GameManager manager) {

                InputHandler.handlePause(
                    manager.pauseCommand
                );

                return Action.NONE;
            }
        },

        PAUSED {

            @Override
            Action handle(GameManager manager) {

                InputHandler.handlePause(
                    manager.pauseCommand
                );

                return Action.NONE;
            }
        },

        LEVEL_COMPLETE {

            @Override
            Action handle(GameManager manager) {

                if (pressed(Input.Keys.ENTER)) {

                    return Action.NEXT;
                }

                return Action.NONE;
            }
        },

        GAME_OVER {

            @Override
            Action handle(GameManager manager) {

                if (pressed(Input.Keys.ESCAPE)) {

                    return Action.MENU;
                }

                if (pressed(Input.Keys.ENTER)) {

                    return Action.RESTART;
                }

                return Action.NONE;
            }
        },

        VICTORY {

            @Override
            Action handle(GameManager manager) {

                if (pressed(Input.Keys.ENTER)

                    || pressed(Input.Keys.ESCAPE)) {

                    return Action.MENU;
                }

                return Action.NONE;
            }
        };

        abstract Action handle(
            GameManager manager
        );
    }

    // =========================
    // GAME STATE DATA
    // =========================

    private State state = State.MAIN_MENU;

    private final Command pauseCommand =
        new PauseCommand(this::togglePause);

    // =========================
    // INPUT HANDLING
    // =========================

    public Action handleInput() {

        return state.handle(this);
    }

    private static boolean pressed(int key) {

        return Gdx.input.isKeyJustPressed(key);
    }

    // =========================
    // PAUSE RECEIVER
    // =========================

    public void togglePause() {

        if (state == State.PLAYING) {

            state = State.PAUSED;

        } else if (state == State.PAUSED) {

            state = State.PLAYING;
        }
    }

    public boolean isPaused() {

        return state == State.PAUSED;
    }

    // =========================
    // STATE TRANSITIONS
    // =========================

    public void startPlaying() {

        state = State.PLAYING;
    }

    public void completeLevel() {

        state = State.LEVEL_COMPLETE;
    }

    public void showMenu() {

        state = State.MAIN_MENU;
    }

    public void showVictory() {

        state = State.VICTORY;
    }

    // =========================
    // PLAYER OBSERVER
    // =========================

    public void onStatsChanged(
        PlayerStats stats
    ) {

        if (state == State.PLAYING

            && stats.getLives() <= 0) {

            state = State.GAME_OVER;
        }
    }

    // =========================
    // GETTERS
    // =========================

    public State getState() {

        return state;
    }

    public boolean isPlaying() {

        return state == State.PLAYING;
    }
}
