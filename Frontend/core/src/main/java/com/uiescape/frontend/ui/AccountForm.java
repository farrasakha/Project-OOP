package com.uiescape.frontend.ui;

import com.badlogic.gdx.graphics.Color;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.badlogic.gdx.utils.Align;

import java.util.function.BiConsumer;

public class AccountForm {

    private final PixelTextField usernameField;
    private final PixelTextField passwordField;

    private final PixelButton submitButton;
    private final PixelButton secondaryButton;

    private final Label messageLabel;

    private final BiConsumer<String, String>
        submitAction;

    private boolean busy;

    public AccountForm(
        Stage stage,
        MenuAssets assets,
        boolean registering,
        BiConsumer<String, String> submitAction,
        Runnable secondaryAction
    ) {

        this.submitAction = submitAction;

        Label.LabelStyle labelStyle =
            new Label.LabelStyle(
                assets.getFont(),
                Color.WHITE
            );

        Label title = new Label(
            registering
                ? "CREATE ACCOUNT"
                : "UI ESCAPE - LOGIN",
            labelStyle
        );

        title.setFontScale(1.7f);
        title.setAlignment(Align.center);
        title.setBounds(155, 282, 330, 45);

        stage.addActor(title);

        Label usernameLabel =
            new Label("Username", labelStyle);

        usernameLabel.setBounds(
            195, 247, 250, 20
        );

        stage.addActor(usernameLabel);

        usernameField = new PixelTextField(
            assets,
            "Enter username",
            false
        );

        usernameField.setBounds(
            190, 205, 260, 42
        );

        stage.addActor(usernameField);

        Label passwordLabel =
            new Label("Password", labelStyle);

        passwordLabel.setBounds(
            195, 183, 250, 20
        );

        stage.addActor(passwordLabel);

        passwordField = new PixelTextField(
            assets,
            "Enter password",
            true
        );

        passwordField.setBounds(
            190, 140, 260, 42
        );

        stage.addActor(passwordField);

        submitButton = new PixelButton(
            assets,
            registering ? "register" : "login",
            registering ? "REGISTER" : "LOGIN",
            this::submit
        );

        submitButton.setBounds(
            245, 83, 150, 50
        );

        stage.addActor(submitButton);

        secondaryButton = new PixelButton(
            assets,
            registering ? "back" : "register",
            registering ? "BACK" : "REGISTER",
            () -> {
                if (!busy) {
                    secondaryAction.run();
                }
            }
        );

        if (registering) {

            secondaryButton.setBounds(
                165, 285, 45, 40
            );

        } else {

            secondaryButton.setBounds(
                245, 31, 150, 50
            );
        }

        stage.addActor(secondaryButton);

        messageLabel = new Label(
            "",
            labelStyle
        );

        messageLabel.setAlignment(Align.center);
        messageLabel.setWrap(true);

        messageLabel.setBounds(
            160, 0, 320, 30
        );

        stage.addActor(messageLabel);

        stage.setKeyboardFocus(usernameField);
    }

    public void submit() {

        if (busy) {

            return;
        }

        String username =
            usernameField.getText();

        String password =
            passwordField.getText();

        if (username.isBlank()
            || password.isEmpty()) {

            setMessage(
                "Isi username dan password!",
                true
            );

            return;
        }

        setBusy(true);

        passwordField.setText("");

        submitAction.accept(
            username,
            password
        );
    }

    public void setBusy(boolean busy) {

        this.busy = busy;

        usernameField.setDisabled(busy);
        passwordField.setDisabled(busy);

        submitButton.setDisabled(busy);
        secondaryButton.setDisabled(busy);
    }

    public boolean isBusy() {

        return busy;
    }

    public void setMessage(
        String message,
        boolean error
    ) {

        messageLabel.setText(
            message == null ? "" : message
        );

        messageLabel.setColor(
            error ? Color.SALMON : Color.LIME
        );
    }

    public void clearPassword() {

        passwordField.setText("");
    }
}
