package com.uiescape.frontend.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;

public class PixelButton extends Button {

    private Image image;
    private Label label;

    public PixelButton(
        MenuAssets assets,
        String assetName,
        String fallbackText,
        Runnable action
    ) {

        super(createStyle(assets, assetName));

        if (assets.hasTexture(assetName)) {

            image = new Image(
                assets.getTexture(assetName)
            );

            image.setScaling(Scaling.fit);
            image.setTouchable(Touchable.disabled);

            add(image).grow();

        } else {

            label = new Label(
                fallbackText,
                new Label.LabelStyle(
                    assets.getFont(),
                    new Color(
                        0.20f, 0.12f, 0.05f, 1f
                    )
                )
            );

            label.setAlignment(Align.center);
            label.setTouchable(Touchable.disabled);

            add(label).grow();
        }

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

    private static ButtonStyle createStyle(
        MenuAssets assets,
        String assetName
    ) {

        ButtonStyle style = new ButtonStyle();

        if (!assets.hasTexture(assetName)) {

            style.up = assets.solid(
                new Color(0.91f, 0.73f, 0.30f, 1f)
            );

            style.over = assets.solid(
                new Color(1f, 0.85f, 0.45f, 1f)
            );

            style.down = assets.solid(
                new Color(0.65f, 0.46f, 0.16f, 1f)
            );

            style.disabled = assets.solid(
                Color.GRAY
            );
        }

        return style;
    }

    @Override
    public void act(float delta) {

        super.act(delta);

        if (image == null) {
            return;
        }

        if (isDisabled()) {

            image.setColor(
                0.5f, 0.5f, 0.5f, 0.8f
            );

        } else if (isPressed()) {

            image.setColor(
                0.75f, 0.75f, 0.75f, 1f
            );

        } else if (isOver()) {

            image.setColor(
                1f, 0.94f, 0.70f, 1f
            );

        } else {

            image.setColor(Color.WHITE);
        }
    }
}
