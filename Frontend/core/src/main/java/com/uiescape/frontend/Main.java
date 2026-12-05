package com.uiescape.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;

import com.badlogic.gdx.graphics.GL20;

import com.uiescape.frontend.gameplay.GameSession;

import com.uiescape.frontend.state.GameManager;

import com.uiescape.frontend.service.LocalAccountService;

public class Main extends ApplicationAdapter {

    private GameManager gameManager;

    @Override
    public void create() {

        GameSession session =
            new GameSession();

        GameHUD hud =
            new GameHUD();

        LocalAccountService accountService =
            new LocalAccountService();

        gameManager = new GameManager(
            session,
            hud,
            accountService,
            accountService
        );

        gameManager.showLogin("");
    }

    @Override
    public void render() {

        float delta = Math.min(
            Gdx.graphics.getDeltaTime(),
            0.05f
        );

        Gdx.gl.glClearColor(
            0.08f,
            0.12f,
            0.10f,
            1f
        );

        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT
        );

        gameManager.update(delta);

        gameManager.render();
    }

    @Override
    public void resize(int width, int height) {

        if (gameManager != null) {

            gameManager.resize(
                width,
                height
            );
        }
    }

    @Override
    public void dispose() {

        if (gameManager != null) {

            gameManager.dispose();

            gameManager = null;
        }
    }
}
