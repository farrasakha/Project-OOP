package com.uiescape.frontend;

import com.badlogic.gdx.Gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.utils.viewport.FitViewport;

import com.uiescape.frontend.player.PlayerStats;
import com.uiescape.frontend.player.WeaponType;

public class GameHUD {

    private static final float WIDTH = 640f;

    private static final float HEIGHT = 360f;

    private final SpriteBatch batch;

    private final BitmapFont font;

    private final GlyphLayout layout;

    private final FitViewport viewport;

    // Textures.

    private final Texture itemSheet;

    private final Texture fruitSheet;

    private final Texture treasureSheet;

    private final Texture acornTexture;

    private final Texture whiteTexture;

    // Icons.

    private final TextureRegion heartIcon;

    private final TextureRegion coinIcon;

    private final TextureRegion keyIcon;

    private final TextureRegion bananaIcon;

    private final TextureRegion acornIcon;

    private final TextureRegion mapIcon;

    private final TextureRegion treasureIcon;

    // Observer data.

    private PlayerStats observedStats;

    private int lives;

    private String coinText = "0";

    private String keyText = "0";

    private boolean bananaWeapon;

    private boolean acornWeapon;

    private boolean hasMap;

    private boolean hiddenTreasure;

    private WeaponType activeWeapon =
        WeaponType.NONE;

    private final PlayerStats.Listener listener =
        this::sync;

    public GameHUD() {

        batch = new SpriteBatch();

        font = new BitmapFont();

        font.getData().setScale(0.9f);

        layout = new GlyphLayout();

        viewport = new FitViewport(
            WIDTH,
            HEIGHT
        );

        itemSheet = loadTexture(
            "ui/dungeons_demo.png"
        );

        fruitSheet = loadTexture(
            "items/Fruit+.png"
        );

        treasureSheet = loadTexture(
            "items/treasure_items.png"
        );

        heartIcon = new TextureRegion(
            itemSheet,
            210, 81,
            12, 13
        );

        coinIcon = new TextureRegion(
            itemSheet,
            193, 81,
            12, 13
        );

        keyIcon = new TextureRegion(
            itemSheet,
            193, 65,
            13, 17
        );

        bananaIcon = new TextureRegion(
            fruitSheet,
            112, 0,
            16, 16
        );

        // Row 7, column 6.

        mapIcon = new TextureRegion(
            treasureSheet,
            160, 192,
            32, 32
        );

        treasureIcon = new TextureRegion(
            treasureSheet,
            128, 96,
            32, 32
        );

        // Optional acorn icon.

        if (Gdx.files.internal(
            "projectiles/acorn.png"
        ).exists()) {

            acornTexture = loadTexture(
                "projectiles/acorn.png"
            );

            acornIcon = new TextureRegion(
                acornTexture
            );

        } else {

            acornTexture = null;

            acornIcon = null;
        }

        // White texture for HUD panels.

        Pixmap pixmap = new Pixmap(
            1, 1,
            Pixmap.Format.RGBA8888
        );

        pixmap.setColor(Color.WHITE);

        pixmap.fill();

        whiteTexture = new Texture(pixmap);

        pixmap.dispose();

        resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
    }

    private Texture loadTexture(String path) {

        Texture texture = new Texture(path);

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        return texture;
    }

    // =========================
    // OBSERVER PATTERN
    // =========================

    public void setStats(PlayerStats stats) {

        if (observedStats != null) {

            observedStats.removeListener(
                listener
            );
        }

        observedStats = stats;

        if (observedStats != null) {

            observedStats.addListener(
                listener
            );

            sync(observedStats);

        } else {

            lives = 0;

            coinText = "0";

            keyText = "0";

            bananaWeapon = false;

            acornWeapon = false;

            hasMap = false;

            hiddenTreasure = false;

            activeWeapon = WeaponType.NONE;
        }
    }

    private void sync(PlayerStats stats) {

        lives = stats.getLives();

        coinText =
            String.valueOf(stats.getCoins());

        keyText =
            String.valueOf(stats.getKeys());

        bananaWeapon =
            stats.hasBananaWeapon();

        acornWeapon =
            stats.hasNutWeapon();

        hasMap =
            stats.hasMap();

        hiddenTreasure =
            stats.hasSecretCollectible();

        activeWeapon =
            stats.getActiveWeapon();
    }

    // =========================
    // RENDER HUD
    // =========================

    public void renderPlaying(
        int stageNumber,
        String interactionMessage
    ) {

        if (observedStats == null) {

            return;
        }

        viewport.apply();

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        batch.begin();

        // Top bar.

        panel(
            0, 318,
            WIDTH, 42,
            0.68f
        );

        renderHearts();

        renderStage(stageNumber);

        renderInventory();

        renderWeapon();

        renderControls();

        renderMessage(interactionMessage);

        batch.setColor(Color.WHITE);

        batch.end();
    }

    private void renderHearts() {

        for (int i = 0;
             i < PlayerStats.MAX_LIVES;
             i++) {

            if (i < lives) {

                batch.setColor(Color.WHITE);

            } else {

                batch.setColor(
                    0.25f,
                    0.25f,
                    0.25f,
                    0.85f
                );
            }

            batch.draw(
                heartIcon,
                12f + i * 25f,
                332f,
                21f,
                23f
            );
        }

        batch.setColor(Color.WHITE);
    }

    private void renderStage(int stageNumber) {

        font.getData().setScale(1.25f);

        font.setColor(Color.WHITE);

        centerText(
            "Stage " + stageNumber,
            WIDTH / 2f,
            350f
        );

        font.getData().setScale(0.9f);
    }

    private void renderInventory() {

        font.setColor(Color.WHITE);

        // Coin.

        batch.draw(
            coinIcon,
            485f, 337f,
            16f, 18f
        );

        font.draw(
            batch,
            coinText,
            506f,
            351f
        );

        // Key.

        batch.draw(
            keyIcon,
            538f, 335f,
            16f, 21f
        );

        font.draw(
            batch,
            keyText,
            559f,
            351f
        );

        // Map appears after exchange.

        if (hasMap) {

            batch.draw(
                mapIcon,
                597f, 332f,
                24f, 24f
            );
        }

        // Hidden Treasure icon.

        if (hiddenTreasure) {

            batch.draw(
                treasureIcon,
                454f, 334f,
                23f, 23f
            );
        }
    }

    private void renderWeapon() {

        float x = 12f;

        float y = 285f;

        if (!bananaWeapon && !acornWeapon) {

            return;
        }

        panel(
            x, y,
            acornWeapon ? 128f : 90f,
            29f,
            0.68f
        );

        if (bananaWeapon) {

            if (activeWeapon == WeaponType.BANANA) {

                batch.setColor(
                    Color.GOLD
                );

                batch.draw(
                    whiteTexture,
                    x + 3f,
                    y + 3f,
                    24f,
                    23f
                );

                batch.setColor(
                    0.20f, 0.20f, 0.20f, 1f
                );

                batch.draw(
                    whiteTexture,
                    x + 5f,
                    y + 5f,
                    20f,
                    19f
                );
            }

            batch.setColor(Color.WHITE);

            batch.draw(
                bananaIcon,
                x + 5f,
                y + 5f,
                20f,
                20f
            );
        }

        if (acornWeapon) {

            if (activeWeapon == WeaponType.ACORN) {

                batch.setColor(Color.GOLD);

                batch.draw(
                    whiteTexture,
                    x + 34f,
                    y + 3f,
                    24f,
                    23f
                );

                batch.setColor(
                    0.20f, 0.20f, 0.20f, 1f
                );

                batch.draw(
                    whiteTexture,
                    x + 36f,
                    y + 5f,
                    20f,
                    19f
                );
            }

            batch.setColor(Color.WHITE);

            if (acornIcon != null) {

                batch.draw(
                    acornIcon,
                    x + 36f,
                    y + 5f,
                    20f,
                    18f
                );

            } else {

                font.setColor(Color.GOLD);

                font.draw(
                    batch,
                    "A",
                    x + 41f,
                    y + 20f
                );
            }

            font.setColor(Color.WHITE);

            font.draw(
                batch,
                "Q / SPC",
                x + 65f,
                y + 19f
            );

        } else {

            font.setColor(Color.WHITE);

            font.draw(
                batch,
                "SPACE",
                x + 34f,
                y + 19f
            );
        }
    }

    private void renderControls() {

        font.getData().setScale(0.8f);

        font.setColor(Color.WHITE);

        panel(
            0f, 0f,
            WIDTH, 18f,
            0.60f
        );

        centerText(
            "WASD: Move   E: Interact   "
                + "SPACE: Shoot   Q: Switch   P: Pause",

            WIDTH / 2f,
            14f
        );

        font.getData().setScale(0.9f);
    }

    private void renderMessage(String message) {

        if (message == null
            || message.isBlank()) {

            return;
        }

        float panelWidth = 460f;

        float x =
            (WIDTH - panelWidth) / 2f;

        panel(
            x, 22f,
            panelWidth, 29f,
            0.78f
        );

        font.setColor(
            message.contains("Hidden Treasure")
                ? Color.GOLD
                : Color.WHITE
        );

        centerText(
            message,
            WIDTH / 2f,
            42f
        );

        font.setColor(Color.WHITE);
    }

    // =========================
    // DRAW HELPERS
    // =========================

    private void panel(
        float x,
        float y,
        float width,
        float height,
        float alpha
    ) {

        batch.setColor(
            0.05f,
            0.07f,
            0.08f,
            alpha
        );

        batch.draw(
            whiteTexture,
            x,
            y,
            width,
            height
        );

        batch.setColor(Color.WHITE);
    }

    private void centerText(
        String text,
        float centerX,
        float y
    ) {

        layout.setText(
            font,
            text
        );

        font.draw(
            batch,
            layout,

            centerX - layout.width / 2f,

            y
        );
    }

    public void resize(int width, int height) {

        viewport.update(
            width,
            height,
            true
        );
    }

    // =========================
    // CLEANUP
    // =========================

    public void dispose() {

        setStats(null);

        batch.dispose();

        font.dispose();

        itemSheet.dispose();

        fruitSheet.dispose();

        treasureSheet.dispose();

        whiteTexture.dispose();

        if (acornTexture != null) {

            acornTexture.dispose();
        }
    }
}
