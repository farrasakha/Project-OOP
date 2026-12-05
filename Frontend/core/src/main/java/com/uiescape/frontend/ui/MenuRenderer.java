package com.uiescape.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.uiescape.frontend.audio.AudioManager;

public class MenuRenderer {

    public static final float WIDTH = 1280f;
    public static final float HEIGHT = 720f;

    public enum Mode {
        MENU,
        OVERLAY,
        JOURNEY
    }

    private final MenuAssets assets;
    private final AudioManager audio;
    private final Stage stage;

    public MenuRenderer(AudioManager audio) {

        this.audio = audio;

        assets = new MenuAssets();

        stage = new Stage(
            new FitViewport(WIDTH, HEIGHT)
        );

        resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
    }

    public void activate() {
        Gdx.input.setInputProcessor(stage);
    }

    public void clear() {

        if (Gdx.input.getInputProcessor() == stage) {
            Gdx.input.setInputProcessor(null);
        }

        stage.clear();
    }

    public Stage getStage() {
        return stage;
    }

    public MenuAssets getAssets() {
        return assets;
    }

    // =========================
    // UI COMPONENTS
    // =========================

    public PixelButton button(
        String assetName,
        String text,
        float x,
        float y,
        float width,
        float height,
        Runnable action
    ) {

        PixelButton button = new PixelButton(
            assets,
            assetName,
            text,
            () -> {

                audio.playSfx("click");
                action.run();
            }
        );

        button.setBounds(
            x, y, width, height
        );

        stage.addActor(button);

        return button;
    }

    public Label label(
        String text,
        float x,
        float y,
        float width,
        float height,
        float scale,
        Color color
    ) {

        Label label = new Label(
            text,
            new Label.LabelStyle(
                assets.getFont(),
                color
            )
        );

        label.setAlignment(Align.center);
        label.setWrap(true);
        label.setFontScale(scale);

        label.setBounds(
            x, y, width, height
        );

        stage.addActor(label);

        return label;
    }

    // =========================
    // UPDATE AND RESIZE
    // =========================

    public void update(float delta) {
        stage.act(delta);
    }

    public void resize(int width, int height) {

        stage.getViewport().update(
            width, height, true
        );
    }

    // =========================
    // RENDER
    // =========================

    public void render(
        Mode mode,
        float elapsed
    ) {

        stage.getViewport().apply();

        Batch batch = stage.getBatch();

        batch.setProjectionMatrix(
            stage.getCamera().combined
        );

        batch.begin();
        batch.setColor(Color.WHITE);

        switch (mode) {

            case MENU ->
                drawMenuBackground(batch);

            case OVERLAY ->
                drawOverlay(batch);

            case JOURNEY ->
                drawJourney(batch, elapsed);
        }

        batch.end();

        stage.draw();
    }

    private void drawMenuBackground(Batch batch) {

        drawSolid(
            batch,
            new Color(0.20f, 0.34f, 0.22f, 1f),
            0, 0, WIDTH, HEIGHT
        );

        Texture background =
            assets.getTexture("start_screen_background");

        if (background != null) {

            batch.draw(
                background,
                0, 0, WIDTH, HEIGHT
            );
        }

        // Dark central panel.
        drawSolid(
            batch,
            new Color(0.04f, 0.11f, 0.07f, 0.88f),
            300f, 25f,
            680f, 670f
        );
    }

    private void drawOverlay(Batch batch) {

        drawSolid(
            batch,
            new Color(0f, 0f, 0f, 0.65f),
            0, 0, WIDTH, HEIGHT
        );

        drawSolid(
            batch,
            new Color(0.08f, 0.15f, 0.10f, 0.95f),
            330f, 85f,
            620f, 550f
        );
    }

    // =========================
    // JOURNEY ANIMATION
    // =========================

    private void drawJourney(
        Batch batch,
        float elapsed
    ) {

        drawSolid(
            batch,
            new Color(0.42f, 0.75f, 0.94f, 1f),
            0, 0, WIDTH, HEIGHT
        );

        // Moving clouds.

        float cloudX =
            1280f - (elapsed * 35f) % 1700f;

        drawAsset(
            batch,
            "clouds",
            cloudX,
            535f,
            300f,
            130f
        );

        float secondCloudX =
            700f - (elapsed * 24f) % 1700f;

        if (secondCloudX < -300f) {
            secondCloudX += 1700f;
        }

        drawAsset(
            batch,
            "clouds",
            secondCloudX,
            435f,
            260f,
            110f
        );

        // Earth platform.

        if (assets.hasTexture("earth_platform")) {

            drawAsset(
                batch,
                "earth_platform",
                0f, -30f,
                WIDTH, 300f
            );

        } else {

            drawSolid(
                batch,
                new Color(0.35f, 0.63f, 0.24f, 1f),
                0f, 0f,
                WIDTH, 180f
            );
        }

        // Moving bus.

        float busX =
            330f + (elapsed * 115f) % 420f;

        float busY =
            180f + MathUtils.sin(elapsed * 7f) * 2f;

        // Moving smoke.

        float smokeOffset =
            (elapsed * 55f) % 90f;

        drawAsset(
            batch,
            "smoke",
            busX - 170f - smokeOffset,
            busY + 15f,
            200f,
            85f
        );

        if (assets.hasTexture("bus")) {

            drawAsset(
                batch,
                "bus",
                busX,
                busY,
                350f,
                175f
            );

        } else {

            drawSolid(
                batch,
                Color.GOLD,
                busX,
                busY,
                300f,
                110f
            );
        }
    }

    // =========================
    // DRAWING HELPERS
    // =========================

    private void drawAsset(
        Batch batch,
        String name,
        float x,
        float y,
        float width,
        float height
    ) {

        Texture texture =
            assets.getTexture(name);

        if (texture != null) {

            batch.setColor(Color.WHITE);

            batch.draw(
                texture,
                x, y,
                width, height
            );
        }
    }

    private void drawSolid(
        Batch batch,
        Color color,
        float x,
        float y,
        float width,
        float height
    ) {

        batch.setColor(color);

        batch.draw(
            assets.getWhiteTexture(),
            x, y,
            width, height
        );

        batch.setColor(Color.WHITE);
    }

    public void dispose() {

        clear();

        stage.dispose();
        assets.dispose();
    }
}
