package com.uiescape.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import java.util.HashMap;
import java.util.Map;

public class MenuAssets {

    private static final String PATH = "ui/menu/";

    private final Map<String, Texture> textures =
        new HashMap<>();

    private final Texture whiteTexture;
    private final BitmapFont font;

    public MenuAssets() {

        Pixmap pixmap = new Pixmap(
            1, 1, Pixmap.Format.RGBA8888
        );

        pixmap.setColor(Color.WHITE);
        pixmap.fill();

        whiteTexture = new Texture(pixmap);
        pixmap.dispose();

        font = new BitmapFont();
        font.getData().setScale(2f);

        font.getRegion().getTexture().setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        String[] names = {
            "start_screen_background",

            "button_login",
            "button_register",
            "button_start",
            "button_continue",
            "button_exit",
            "button_resume",
            "button_main_menu",
            "button_next_level",
            "button_retry",
            "button_back",
            "button_logout",

            "input_field",

            "clouds",
            "bus",
            "smoke",
            "earth_platform"
        };

        for (String name : names) {
            load(name);
        }
    }

    private void load(String name) {

        String path = PATH + name + ".png";

        // Compatibility with earlier asset names.
        if (!Gdx.files.internal(path).exists()) {

            String alternative = switch (name) {
                case "start_screen_background" -> "background";
                case "clouds" -> "cloud";
                case "earth_platform" -> "earth";
                default -> name.startsWith("button_")
                    ? name.substring(7)
                    : name;
            };

            path = PATH + alternative + ".png";
        }

        if (!Gdx.files.internal(path).exists()) {

            Gdx.app.log(
                "MenuAssets",
                "Missing asset: " + name
            );

            return;
        }

        try {

            Texture texture = new Texture(path);

            texture.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest
            );

            textures.put(name, texture);

        } catch (RuntimeException exception) {

            Gdx.app.error(
                "MenuAssets",
                "Failed to load: " + path,
                exception
            );
        }
    }

    public Texture getTexture(String name) {
        return textures.get(name);
    }

    public boolean hasTexture(String name) {
        return textures.containsKey(name);
    }

    public TextureRegionDrawable drawable(String name) {

        Texture texture = textures.get(name);

        if (texture == null) {
            return null;
        }

        return new TextureRegionDrawable(
            new TextureRegion(texture)
        );
    }

    public Drawable solid(Color color) {

        TextureRegionDrawable drawable =
            new TextureRegionDrawable(
                new TextureRegion(whiteTexture)
            );

        return drawable.tint(color);
    }

    public Texture getWhiteTexture() {
        return whiteTexture;
    }

    public BitmapFont getFont() {
        return font;
    }

    public void dispose() {

        for (Texture texture : textures.values()) {
            texture.dispose();
        }

        textures.clear();

        font.dispose();
        whiteTexture.dispose();
    }
}
