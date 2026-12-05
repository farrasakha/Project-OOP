package com.uiescape.frontend.state;

import com.badlogic.gdx.Input;

import com.uiescape.frontend.ui.AccountForm;

public class LoginState extends UiState {

    private final String initialMessage;

    private AccountForm form;

    public LoginState(GameManager manager) {

        this(manager, "");
    }

    public LoginState(
        GameManager manager,
        String initialMessage
    ) {

        super(manager);

        this.initialMessage = initialMessage;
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
            false,
            this::login,
            manager::showRegister
        );

        if (!initialMessage.isEmpty()) {

            form.setMessage(
                initialMessage,
                false
            );
        }
    }

    private void login(
        String username,
        String password
    ) {

        manager.getAudio().playSfx("click");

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

                    form.setMessage(error, true);

                    return;
                }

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

    @Override
    public void handleInput(float delta) {

        if (pressed(Input.Keys.ENTER)) {

            form.submit();
        }

        if (pressed(Input.Keys.ESCAPE)
            && !form.isBusy()) {

            manager.requestExit();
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
