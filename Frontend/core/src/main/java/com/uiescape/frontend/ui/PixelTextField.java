package com.uiescape.frontend.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;

public class PixelTextField extends TextField {

    public PixelTextField(
        MenuAssets assets,
        String hint,
        boolean password
    ) {

        super("", createStyle(assets));

        setMessageText(hint);
        setAlignment(Align.center);

        if (password) {

            setPasswordMode(true);
            setPasswordCharacter('*');
            setMaxLength(64);

        } else {

            setMaxLength(24);
        }
    }

    private static TextFieldStyle createStyle(
        MenuAssets assets
    ) {

        TextFieldStyle style = new TextFieldStyle();

        style.font = assets.getFont();

        style.fontColor = new Color(
            0.18f, 0.12f, 0.06f, 1f
        );

        style.messageFont = assets.getFont();

        style.messageFontColor = new Color(
            0.45f, 0.34f, 0.22f, 1f
        );

        Drawable background =
            assets.drawable("input_field");

        if (background == null) {

            background = assets.solid(
                new Color(
                    0.98f, 0.87f, 0.62f, 1f
                )
            );
        }

        background.setMinWidth(0f);
        background.setMinHeight(0f);

        background.setLeftWidth(24f);
        background.setRightWidth(24f);
        background.setTopHeight(10f);
        background.setBottomHeight(10f);

        style.background = background;
        style.focusedBackground = background;
        style.disabledBackground = background;

        style.cursor = assets.solid(Color.BLACK);
        style.cursor.setMinWidth(2f);

        style.selection = assets.solid(
            new Color(
                0.40f, 0.58f, 0.85f, 0.5f
            )
        );

        return style;
    }
}
