package com.uiescape.frontend.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import java.util.function.BiConsumer;

public class AccountForm {

    private final PixelTextField usernameField;
    private final PixelTextField passwordField;

    private final PixelButton submitButton;
    private final PixelButton secondaryButton;

    private final Label messageLabel;

    // Connection mode indicator.

    private final Label modeLabel;

    private final BiConsumer<String, String>
        submitAction;

    private boolean busy;

    // =========================
    // CONSTRUCTOR
    // =========================

    public AccountForm(
        MenuRenderer ui,
        boolean registering,
        BiConsumer<String, String> submitAction,
        Runnable secondaryAction
    ) {

        this.submitAction = submitAction;

        // Game title.

        ui.label(
            "UI ESCAPE",
            340, 570,
            600, 100,
            2f,
            Color.GOLD
        );

        // Login or Register title.

        ui.label(

            registering
                ? "CREATE ACCOUNT"
                : "LOGIN",

            340, 510,
            600, 60,
            1.2f,
            Color.WHITE
        );

        // =========================
        // USERNAME FIELD
        // =========================

        ui.label(
            "Username",
            400, 456,
            480, 44,
            0.9f,
            Color.WHITE
        );

        usernameField = new PixelTextField(
            ui.getAssets(),
            "Enter username",
            false
        );

        usernameField.setMaxLength(20);

        usernameField.setBounds(
            400, 375,
            480, 80
        );

        ui.getStage().addActor(
            usernameField
        );

        // =========================
        // PASSWORD FIELD
        // =========================

        ui.label(
            "Password",
            400, 325,
            480, 44,
            0.9f,
            Color.WHITE
        );

        passwordField = new PixelTextField(
            ui.getAssets(),
            "Enter password",
            true
        );

        passwordField.setBounds(
            400, 240,
            480, 80
        );

        ui.getStage().addActor(
            passwordField
        );

        // =========================
        // FORM BUTTONS
        // =========================

        if (registering) {

            submitButton = ui.button(
                "button_register",
                "REGISTER",
                460, 125,
                360, 100,
                this::submit
            );

            secondaryButton = ui.button(
                "button_back",
                "BACK",
                335, 135,
                90, 80,

                () -> {

                    if (!busy) {

                        secondaryAction.run();
                    }
                }
            );

        } else {

            submitButton = ui.button(
                "button_login",
                "LOGIN",
                370, 125,
                260, 100,
                this::submit
            );

            secondaryButton = ui.button(
                "button_register",
                "REGISTER",
                650, 125,
                260, 100,

                () -> {

                    if (!busy) {

                        secondaryAction.run();
                    }
                }
            );
        }

        // =========================
        // STATUS MESSAGE
        // =========================

        messageLabel = ui.label(
            "",
            330, 50,
            620, 60,
            0.75f,
            Color.WHITE
        );

        // =========================
        // ONLINE/OFFLINE MODE
        // =========================

        modeLabel = ui.label(
            "",
            340, 27,
            600, 23,
            0.65f,
            Color.WHITE
        );

        // Initial keyboard focus.

        ui.getStage().setKeyboardFocus(
            usernameField
        );
    }

    // =========================
    // SUBMIT FORM
    // =========================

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

    // =========================
    // BUSY STATE
    // =========================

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

    // =========================
    // MESSAGE
    // =========================

    public void setMessage(
        String text,
        boolean error
    ) {

        messageLabel.setText(

            text == null

                ? ""

                : text
        );

        messageLabel.setColor(

            error

                ? Color.SALMON

                : Color.LIME
        );
    }

    // =========================
    // CONNECTION MODE
    // =========================

    public void setMode(String text) {

        modeLabel.setText(

            text == null

                ? ""

                : text
        );
    }

    // =========================
    // PASSWORD CLEANUP
    // =========================

    public void clearPassword() {

        passwordField.setText("");
    }
}
