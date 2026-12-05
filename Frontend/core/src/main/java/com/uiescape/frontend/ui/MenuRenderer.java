package com.uiescape.frontend.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MenuRenderer {

    public static final float WIDTH = 640f;
    public static final float HEIGHT = 360f;

    private final MenuAssets assets;

    private final SpriteBatch batch =
        new SpriteBatch();

    public MenuRenderer(MenuAssets assets) {

        this.assets = assets;
    }

    private void begin(Viewport viewport) {

        viewport.apply();

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        batch.begin();

        batch.setColor(Color.WHITE);
    }

    private void end() {

        batch.setColor(Color.WHITE);

        batch.end();
    }

    private void fill(
        Color color,
        float x,
        float y,
        float width,
        float height
    ) {

        batch.setColor(color);

        batch.draw(
            assets.getWhiteTexture(),
            x,
            y,
            width,
            height
        );

        batch.setColor(Color.WHITE);
    }

    private void image(
        String name,
        float x,
        float y,
        float width,
        float height
    ) {

        Texture texture = assets.get(name);

        if (texture != null) {

            batch.draw(
                texture,
                x,
                y,
                width,
                height
            );
        }
    }

    public void renderMenu(Viewport viewport) {

        begin(viewport);

        fill(
            Color.FOREST,
            0, 0,
            WIDTH, HEIGHT
        );

        image(
            "background",
            0, 0,
            WIDTH, HEIGHT
        );

        // Dark panel behind the form and buttons.

        fill(
            new Color(0.05f, 0.10f, 0.06f, 0.78f),
            155, 20,
            330, 320
        );

        end();
    }

    public void renderOverlay(Viewport viewport) {

        begin(viewport);

        fill(
            new Color(0f, 0f, 0f, 0.65f),
            0, 0,
            WIDTH, HEIGHT
        );

        fill(
            new Color(0.12f, 0.22f, 0.14f, 0.95f),
            165, 65,
            310, 230
        );

        end();
    }

    public void renderTravel(
        Viewport viewport,
        float time
    ) {

        begin(viewport);

        fill(
            new Color(0.42f, 0.77f, 0.94f, 1f),
            0, 0,
            WIDTH, HEIGHT
        );

        // Moving clouds.

        float cloudX =
            ((time * 20f) % 850f) - 210f;

        image("cloud", cloudX, 245, 190, 95);

        image(
            "cloud",
            ((cloudX + 425f + 210f) % 850f) - 210f,
            205,
            160,
            80
        );

        // Grass platform.

        image(
            "earth",
            0, -10,
            WIDTH, 150
        );

        // Bus movement and subtle bouncing.

        float busX =
            ((time * 65f) % 900f) - 180f;

        float bounce =
            MathUtils.sin(time * 12f) * 1.5f;

        image(
            "smoke",
            busX - 110f,
            82f + bounce,
            130f,
            54f
        );

        if (assets.get("bus") != null) {

            image(
                "bus",
                busX,
                88f + bounce,
                180f,
                90f
            );

        } else {

            // Simple bus fallback.

            fill(
                Color.GOLD,
                busX,
                100f,
                150f,
                45f
            );
        }

        end();
    }

    public void dispose() {

        batch.dispose();
    }
}
