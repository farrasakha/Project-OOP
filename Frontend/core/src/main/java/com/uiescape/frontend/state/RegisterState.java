package com.uiescape.frontend.state;

import com.badlogic.gdx.Input;

import com.uiescape.frontend.ui.AccountForm;

public class RegisterState extends UiState {

    private AccountForm form;

    public RegisterState(GameManager manager) {

        super(manager);
    }

    @Override
    public void enter() {

        manager.playMenuMusic();

        super.enter();
    }

    @Override
    protected void build() {

        form = new AccountForm(
            stage,
            assets,
            true,
            this::register,
            () -> manager.showLogin("")
        );
    }

    private void register(
        String username,
        String password
    ) {

        manager.getAudio().playSfx("click");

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

        if (pressed(Input.Keys.ESCAPE)
            && !form.isBusy()) {

            manager.showLogin("");

            return;
        }

        if (pressed(Input.Keys.ENTER)) {

            form.submit();
        }
    }

    @Override
    public void exit() {

        if (form != null) {

            form.clearPassword();

            form = null;
        }

        super.exit();
    }
}
