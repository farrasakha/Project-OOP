package com.uiescape.frontend.ui;

import com.badlogic.gdx.Gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MenuAssets {

    private static final String ROOT = "ui/menu/";

    private final Map<String, Texture> textures =
        new HashMap<>();

    private final Map<Integer, Texture> solidTextures =
        new HashMap<>();

    private final Set<String> missing =
        new HashSet<>();

    private final BitmapFont font =
        new BitmapFont();

    private final Texture whiteTexture;

    public MenuAssets() {

        whiteTexture = createSolidTexture(
            Color.WHITE
        );

        font.getRegion().getTexture().setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );
    }

    public Texture get(String name) {

        if (missing.contains(name)) {

            return null;
        }

        Texture cached = textures.get(name);

        if (cached != null) {

            return cached;
        }

        String path = ROOT + name + ".png";

        if (!Gdx.files.internal(path).exists()) {

            Gdx.app.log(
                "MenuAssets",
                "Missing asset: " + path
            );

            missing.add(name);

            return null;
        }

        try {

            Texture texture = new Texture(path);

            texture.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest
            );

            textures.put(name, texture);

            return texture;

        } catch (RuntimeException e) {

            Gdx.app.error(
                "MenuAssets",
                "Failed to load: " + path,
                e
            );

            missing.add(name);

            return null;
        }
    }

    public TextureRegionDrawable drawable(
        String name,
        Color fallbackColor
    ) {

        Texture texture = get(name);

        if (texture != null) {

            return new TextureRegionDrawable(
                new TextureRegion(texture)
            );
        }

        return solid(fallbackColor);
    }

    public TextureRegionDrawable solid(
        Color color
    ) {

        int key = Color.rgba8888(color);

        Texture texture =
            solidTextures.get(key);

        if (texture == null) {

            texture = createSolidTexture(color);

            solidTextures.put(key, texture);
        }

        return new TextureRegionDrawable(
            new TextureRegion(texture)
        );
    }

    private Texture createSolidTexture(
        Color color
    ) {

        Pixmap pixmap = new Pixmap(
            1, 1,
            Pixmap.Format.RGBA8888
        );

        try {

            pixmap.setColor(color);

            pixmap.fill();

            return new Texture(pixmap);

        } finally {

            pixmap.dispose();
        }
    }

    public BitmapFont getFont() {

        return font;
    }

    public Texture getWhiteTexture() {

        return whiteTexture;
    }

    public void dispose() {

        for (Texture texture : textures.values()) {

            texture.dispose();
        }

        for (Texture texture : solidTextures.values()) {

            texture.dispose();
        }

        textures.clear();

        solidTextures.clear();

        missing.clear();

        font.dispose();

        whiteTexture.dispose();
    }
}
