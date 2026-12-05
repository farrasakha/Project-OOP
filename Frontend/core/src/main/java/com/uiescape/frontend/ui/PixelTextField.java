package com.uiescape.frontend.ui;

import com.badlogic.gdx.graphics.Color;

import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

public class PixelTextField extends TextField {

    public PixelTextField(
        MenuAssets assets,
        String placeholder,
        boolean password
    ) {

        super("", createStyle(assets));

        setMessageText(placeholder);

        setMaxLength(password ? 64 : 24);

        if (password) {

            setPasswordCharacter('*');

            setPasswordMode(true);
        }
    }

    private static TextFieldStyle createStyle(
        MenuAssets assets
    ) {

        TextFieldStyle style =
            new TextFieldStyle();

        style.font = assets.getFont();

        style.fontColor = new Color(
            0.22f,
            0.15f,
            0.08f,
            1f
        );

        style.messageFont = assets.getFont();

        style.messageFontColor = Color.DARK_GRAY;

        TextureRegionDrawable background =
            assets.drawable(
                "input_field",
                new Color(1f, 0.88f, 0.55f, 1f)
            );

        background.setMinWidth(0f);
        background.setMinHeight(0f);

        background.setLeftWidth(16f);
        background.setRightWidth(16f);

        background.setTopHeight(5f);
        background.setBottomHeight(5f);

        style.background = background;

        style.focusedBackground =
            background.tint(
                new Color(1f, 1f, 0.85f, 1f)
            );

        style.cursor =
            assets.solid(Color.BROWN);

        style.cursor.setMinWidth(2f);

        style.selection =
            assets.solid(
                new Color(0.7f, 0.5f, 0.2f, 0.5f)
            );

        return style;
    }
}
