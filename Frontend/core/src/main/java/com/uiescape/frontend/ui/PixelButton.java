package com.uiescape.frontend.ui;

import com.badlogic.gdx.graphics.Color;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

public class PixelButton extends TextButton {

    public PixelButton(
        MenuAssets assets,
        String imageName,
        String fallbackText,
        Runnable action
    ) {

        super(
            assets.get(imageName) != null
                ? ""
                : fallbackText,

            createStyle(assets, imageName)
        );

        addListener(new ClickListener() {

            @Override
            public void clicked(
                InputEvent event,
                float x,
                float y
            ) {

                if (!isDisabled()) {

                    action.run();
                }
            }
        });
    }

    private static TextButtonStyle createStyle(
        MenuAssets assets,
        String imageName
    ) {

        TextureRegionDrawable background;

        if (assets.get(imageName) != null) {

            background = assets.drawable(
                imageName,
                Color.GOLD
            );

        } else {

            background = assets.drawable(
                "input_field",
                Color.GOLD
            );
        }

        background.setMinWidth(0f);
        background.setMinHeight(0f);

        TextButtonStyle style =
            new TextButtonStyle();

        style.font = assets.getFont();

        style.fontColor = new Color(
            0.20f,
            0.12f,
            0.06f,
            1f
        );

        style.up = background;

        style.over = background.tint(
            new Color(1f, 1f, 0.85f, 1f)
        );

        style.down = background.tint(
            new Color(0.75f, 0.75f, 0.75f, 1f)
        );

        style.disabled = background.tint(
            new Color(0.45f, 0.45f, 0.45f, 1f)
        );

        style.disabledFontColor = Color.DARK_GRAY;

        return style;
    }
}
