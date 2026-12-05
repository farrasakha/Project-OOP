package com.uiescape.frontend.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.uiescape.frontend.ui.MenuAssets;
import com.uiescape.frontend.ui.MenuRenderer;
import com.uiescape.frontend.ui.PixelButton;

public abstract class UiState implements GameState {

    protected final GameManager manager;

    protected final MenuAssets assets;

    protected Stage stage;

    protected UiState(GameManager manager) {

        this.manager = manager;

        this.assets = manager.getMenuAssets();
    }

    @Override
    public void enter() {

        stage = new Stage(

            new FitViewport(
                MenuRenderer.WIDTH,
                MenuRenderer.HEIGHT
            )
        );

        build();

        Gdx.input.setInputProcessor(stage);
    }

    protected abstract void build();

    protected PixelButton button(
        String image,
        String fallback,
        float x,
        float y,
        float width,
        float height,
        Runnable action
    ) {

        PixelButton button = new PixelButton(
            assets,
            image,
            fallback,

            () -> {

                manager.getAudio().playSfx("click");

                action.run();
            }
        );

        button.setBounds(
            x, y,
            width, height
        );

        stage.addActor(button);

        return button;
    }

    protected Label label(
        String text,
        float x,
        float y,
        float width,
        float height,
        float scale,
        Color color
    ) {

        Label result = new Label(
            text,
            new Label.LabelStyle(
                assets.getFont(),
                color
            )
        );

        result.setFontScale(scale);
        result.setAlignment(Align.center);
        result.setWrap(true);

        result.setBounds(
            x, y,
            width, height
        );

        stage.addActor(result);

        return result;
    }

    protected boolean pressed(int key) {

        return Gdx.input.isKeyJustPressed(key);
    }

    @Override
    public void update(float delta) {

        stage.act(delta);
    }

    protected void renderBackground() {

        manager.getMenuRenderer()
            .renderMenu(stage.getViewport());
    }

    @Override
    public void render() {

        renderBackground();

        stage.getViewport().apply();

        stage.draw();
    }

    @Override
    public void resize(int width, int height) {

        if (stage != null) {

            stage.getViewport().update(
                width,
                height,
                true
            );
        }
    }

    @Override
    public void exit() {

        if (stage != null) {

            if (Gdx.input.getInputProcessor()
                == stage) {

                Gdx.input.setInputProcessor(null);
            }

            stage.dispose();

            stage = null;
        }
    }
}
