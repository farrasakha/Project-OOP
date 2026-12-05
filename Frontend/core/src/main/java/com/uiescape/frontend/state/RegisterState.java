package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import com.uiescape.frontend.ui.AccountForm;
import com.uiescape.frontend.ui.MenuRenderer;

public class RegisterState implements GameState {

    private final GameManager manager;

    private AccountForm form;

    public RegisterState(GameManager manager) {
        this.manager = manager;
    }

    @Override
    public void enter() {

        manager.playMenuMusic();

        MenuRenderer ui = manager.getMenu();

        ui.activate();

        form = new AccountForm(
            ui,
            true,
            this::register,
            () -> manager.showLogin("")
        );
    }

    private void register(
        String username,
        String password
    ) {

        form.setMessage(
            "Creating account...",
            false
        );

        manager.getAuthService().register(
            username,
            password,

            (account, error) -> {

                if (!manager.isCurrent(this)) {
                    return;
                }

                if (error != null) {

                    form.setBusy(false);
                    form.setMessage(error, true);

                    return;
                }

                manager.showLogin(
                    "Account created! Please login."
                );
            }
        );
    }

    @Override
    public void handleInput(float delta) {

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.ESCAPE
        ) && !form.isBusy()) {

            manager.showLogin("");

            return;
        }

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.ENTER
        )) {

            form.submit();
        }
    }

    @Override
    public void render() {

        manager.getMenu().render(
            MenuRenderer.Mode.MENU,
            0f
        );
    }

    @Override
    public void exit() {

        if (form != null) {

            form.clearPassword();
            form = null;
        }
    }
}
