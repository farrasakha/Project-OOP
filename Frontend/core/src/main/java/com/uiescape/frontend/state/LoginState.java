package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import com.uiescape.frontend.ui.AccountForm;
import com.uiescape.frontend.ui.MenuRenderer;

public class LoginState implements GameState {

    private final GameManager manager;

    private final String initialMessage;

    private AccountForm form;

    // =========================
    // CONSTRUCTORS
    // =========================

    public LoginState(GameManager manager) {

        this(manager, "");
    }

    public LoginState(
        GameManager manager,
        String initialMessage
    ) {

        this.manager = manager;

        this.initialMessage =
            initialMessage == null
                ? ""
                : initialMessage;
    }

    // =========================
    // ENTER LOGIN SCREEN
    // =========================

    @Override
    public void enter() {

        manager.playMenuMusic();

        MenuRenderer ui =
            manager.getMenu();

        ui.activate();

        form = new AccountForm(
            ui,
            false,
            this::login,
            manager::showRegister
        );

        // Disable form while checking backend.

        form.setBusy(true);

        form.setMode(
            "Menghubungkan ke server..."
        );

        if (!initialMessage.isEmpty()) {

            form.setMessage(
                initialMessage,
                false
            );
        }

        // =========================
        // HEALTH CHECK
        // =========================

        manager.getAccounts().prepare(

            (mode, error) -> {

                if (!manager.isCurrent(this)) {

                    return;
                }

                form.setBusy(false);

                form.setMode(
                    manager.getAccounts()
                        .getModeLabel()
                );
            }
        );
    }

    // =========================
    // LOGIN
    // =========================

    private void login(
        String username,
        String password
    ) {

        form.setMessage(
            "Signing in...",
            false
        );

        manager.getAuthService().login(
            username,
            password,

            (account, error) -> {

                if (!manager.isCurrent(this)) {

                    return;
                }

                if (error != null) {

                    form.setBusy(false);

                    form.setMessage(
                        error,
                        true
                    );

                    return;
                }

                form.setMessage(
                    "Loading progress...",
                    false
                );

                // Load progress after login.

                manager.getProgressService().load(
                    account,

                    (progress, loadError) -> {

                        if (!manager.isCurrent(this)) {

                            return;
                        }

                        if (loadError != null) {

                            form.setBusy(false);

                            form.setMessage(
                                loadError,
                                true
                            );

                            return;
                        }

                        manager.acceptAccount(
                            account,
                            progress
                        );
                    }
                );
            }
        );
    }

    // =========================
    // KEYBOARD INPUT
    // =========================

    @Override
    public void handleInput(float delta) {

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.ENTER
        )) {

            form.submit();
        }
    }

    // =========================
    // RENDER
    // =========================

    @Override
    public void render() {

        manager.getMenu().render(
            MenuRenderer.Mode.MENU,
            0f
        );
    }

    // =========================
    // EXIT STATE
    // =========================

    @Override
    public void exit() {

        if (form != null) {

            form.clearPassword();

            form = null;
        }
    }
}
