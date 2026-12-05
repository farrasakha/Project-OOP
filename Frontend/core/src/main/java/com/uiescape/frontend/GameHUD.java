package com.uiescape.frontend;

import com.badlogic.gdx.Gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.uiescape.frontend.level.MapKeys;
import com.uiescape.frontend.player.PlayerStats;
import com.uiescape.frontend.player.WeaponType;

public class GameHUD {

    private static final float HUD_WIDTH = 640f;

    private static final float ACHIEVEMENT_DURATION = 4f;

    private static final Color PANEL_COLOR =
        new Color(0.07f, 0.10f, 0.08f, 0.82f);

    private static final Color SLOT_COLOR =
        new Color(0.18f, 0.23f, 0.18f, 1f);

    private static final Color ACTIVE_BORDER =
        new Color(1f, 0.83f, 0.32f, 1f);

    private static final Color INACTIVE_BORDER =
        new Color(0.48f, 0.54f, 0.46f, 1f);

    private static final Color LOCKED_COLOR =
        new Color(0.35f, 0.35f, 0.35f, 0.65f);

    // =========================
    // RENDERING RESOURCES
    // =========================

    private final SpriteBatch batch;

    private final BitmapFont font;
    private final GlyphLayout layout;

    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private final Texture whiteTexture;

    private final Texture itemSheet;
    private final Texture fruitSheet;
    private final Texture treasureSheet;

    private Texture acornTexture;

    // =========================
    // ICONS
    // =========================

    private final TextureRegion heartIcon;
    private final TextureRegion coinIcon;
    private final TextureRegion keyIcon;

    private final TextureRegion bananaIcon;
    private final TextureRegion mapIcon;
    private final TextureRegion treasureIcon;

    private TextureRegion acornIcon;

    // =========================
    // DISPLAY DATA
    // =========================

    private PlayerStats observedStats;

    private int lives;

    private String coinText = "0";
    private String keyText = "0";

    private boolean bananaOwned;
    private boolean acornOwned;

    private boolean hasMap;
    private boolean hasTreasure;

    // Level 3 map counter.
    private int collectedMaps;

    private WeaponType activeWeapon =
        WeaponType.NONE;

    private float achievementTimer;

    private int displayedStage = -1;

    private String stageText = "";

    // =========================
    // OBSERVER LISTENERS
    // =========================

    private final PlayerStats.Listener listener =
        this::sync;

    private final PlayerStats.EventListener eventListener =
        this::onPlayerEvent;

    // =========================
    // INITIALIZATION
    // =========================

    public GameHUD() {

        batch = new SpriteBatch();

        font = new BitmapFont();

        font.getData().setScale(0.85f);

        layout = new GlyphLayout();

        camera = new OrthographicCamera();

        viewport = new FitViewport(
            HUD_WIDTH,
            480f,
            camera
        );

        // White texture for UI panels.

        Pixmap pixmap = new Pixmap(
            1,
            1,
            Pixmap.Format.RGBA8888
        );

        pixmap.setColor(Color.WHITE);

        pixmap.fill();

        whiteTexture = new Texture(pixmap);

        pixmap.dispose();

        // Heart, coin and key icons.

        itemSheet = loadTexture(
            "ui/dungeons_demo.png"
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

        // Banana weapon.

        fruitSheet = loadTexture(
            "items/Fruit+.png"
        );

        bananaIcon = new TextureRegion(
            fruitSheet,
            112, 0,
            16, 16
        );

        // Map and secret collectible.

        treasureSheet = loadTexture(
            "items/treasure_items.png"
        );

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

            Gdx.app.log(
                "GameHUD",
                "Acorn icon unavailable. Using text fallback."
            );
        }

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
    // RESPONSIVE HUD
    // =========================

    public void setMapSize(
        float mapWidth,
        float mapHeight
    ) {

        if (mapWidth <= 0f || mapHeight <= 0f) {

            return;
        }

        float hudHeight =
            HUD_WIDTH * mapHeight / mapWidth;

        viewport.setWorldSize(
            HUD_WIDTH,
            hudHeight
        );

        resize(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );
    }

    // =========================
    // OBSERVER REGISTRATION
    // =========================

    public void setStats(PlayerStats stats) {

        if (observedStats != null) {

            observedStats.removeListener(
                listener
            );

            observedStats.removeEventListener(
                eventListener
            );
        }

        resetDisplayData();

        observedStats = stats;

        if (observedStats != null) {

            observedStats.addListener(
                listener
            );

            observedStats.addEventListener(
                eventListener
            );

            sync(observedStats);
        }
    }

    private void resetDisplayData() {

        lives = 0;

        coinText = "0";
        keyText = "0";

        bananaOwned = false;
        acornOwned = false;

        hasMap = false;
        hasTreasure = false;

        collectedMaps = 0;

        activeWeapon = WeaponType.NONE;

        achievementTimer = 0f;

        displayedStage = -1;

        stageText = "";
    }

    // =========================
    // OBSERVER DATA UPDATE
    // =========================

    private void sync(PlayerStats stats) {

        lives = stats.getLives();

        coinText = String.valueOf(
            stats.getCoins()
        );

        keyText = String.valueOf(
            stats.getKeys()
        );

        bananaOwned =
            stats.hasBananaWeapon();

        acornOwned =
            stats.hasNutWeapon();

        activeWeapon =
            stats.getActiveWeapon();

        hasMap =
            stats.hasMap();

        hasTreasure =
            stats.hasSecretCollectible();

        collectedMaps =
            stats.getCollectedMaps();
    }

    private void onPlayerEvent(
        PlayerStats stats,
        PlayerStats.Event event
    ) {

        if (event ==
            PlayerStats.Event.SECRET_COLLECTIBLE_ACQUIRED) {

            achievementTimer =
                ACHIEVEMENT_DURATION;
        }
    }

    // =========================
    // HUD UPDATE
    // =========================

    public void update(float delta) {

        achievementTimer = Math.max(
            0f,
            achievementTimer - delta
        );
    }

    // =========================
    // MAIN HUD RENDER
    // =========================

    public void renderPlaying(
        int stageNumber,
        String message
    ) {

        if (observedStats == null) {

            return;
        }

        if (displayedStage != stageNumber) {

            displayedStage = stageNumber;

            stageText =
                "Stage " + stageNumber;
        }

        viewport.apply();

        camera.update();

        batch.setProjectionMatrix(
            camera.combined
        );

        float width =
            viewport.getWorldWidth();

        float height =
            viewport.getWorldHeight();

        batch.begin();

        batch.setColor(Color.WHITE);

        renderHealth(height);

        renderStage(width, height);

        boolean levelThree =
            stageNumber == 3;

        // Different inventory for Level 3.

        if (levelThree) {

            renderMapCounter(
                width,
                height
            );

        } else {

            renderInventory(
                width,
                height
            );

            renderWeapons(
                height,
                stageNumber
            );
        }

        float notificationY = 8f;

        boolean duplicateAchievement =

            achievementTimer > 0f

                && message != null

                && message.startsWith(
                "Achievement: Hidden Treasure"
            );

        if (message != null

            && !message.isBlank()

            && !duplicateAchievement) {

            float panelHeight =
                renderMessage(
                    message,
                    width
                );

            notificationY += panelHeight + 8f;

        } else if (achievementTimer <= 0f) {

            String controls = levelThree

                ? "WASD: Move   P / ESC: Pause"

                : "WASD: Move   E: Interact   "
                + "SPACE: Shoot   P / ESC: Pause";

            drawCentered(
                controls,
                0f,
                width,
                16f,
                Color.WHITE,
                0.70f
            );
        }

        if (achievementTimer > 0f) {

            renderAchievement(
                width,
                notificationY
            );
        }

        batch.end();
    }

    // =========================
    // HEALTH HUD
    // =========================

    private void renderHealth(float height) {

        drawRect(
            PANEL_COLOR,
            8f,
            height - 46f,
            104f,
            38f
        );

        for (int i = 0;
             i < PlayerStats.MAX_LIVES;
             i++) {

            batch.setColor(
                i < lives
                    ? Color.WHITE
                    : LOCKED_COLOR
            );

            batch.draw(
                heartIcon,
                17f + i * 28f,
                height - 38f,
                23f,
                25f
            );
        }

        batch.setColor(Color.WHITE);
    }

    // =========================
    // STAGE TITLE
    // =========================

    private void renderStage(
        float width,
        float height
    ) {

        drawRect(
            PANEL_COLOR,
            width / 2f - 60f,
            height - 38f,
            120f,
            30f
        );

        drawCentered(
            stageText,
            0f,
            width,
            height - 16f,
            Color.WHITE,
            1.15f
        );
    }

    // =========================
    // LEVEL 3 MAP COUNTER
    // =========================

    private void renderMapCounter(
        float width,
        float height
    ) {

        float panelWidth = 125f;

        float panelX =
            width - panelWidth - 8f;

        float panelY =
            height - 46f;

        drawRect(
            PANEL_COLOR,
            panelX,
            panelY,
            panelWidth,
            38f
        );

        batch.draw(
            mapIcon,
            panelX + 7f,
            panelY + 4f,
            30f,
            30f
        );

        drawText(
            "Peta " + collectedMaps
                + "/"
                + MapKeys.REQUIRED_MAP_PICKUPS,

            panelX + 43f,

            panelY + 25f,

            Color.GOLD,

            0.95f
        );
    }

    // =========================
    // LEVEL 1 AND 2 INVENTORY
    // =========================

    private void renderInventory(
        float width,
        float height
    ) {

        float panelX =
            width - 108f;

        float panelHeight = 64f;

        if (hasMap) {
            panelHeight += 34f;
        }

        if (hasTreasure) {
            panelHeight += 28f;
        }

        drawRect(
            PANEL_COLOR,
            panelX,
            height - panelHeight - 8f,
            100f,
            panelHeight
        );

        // Coin.

        batch.draw(
            coinIcon,
            panelX + 10f,
            height - 34f,
            20f,
            21f
        );

        drawText(
            coinText,
            panelX + 43f,
            height - 17f,
            Color.WHITE,
            1f
        );

        // Key.

        batch.draw(
            keyIcon,
            panelX + 11f,
            height - 63f,
            19f,
            25f
        );

        drawText(
            keyText,
            panelX + 43f,
            height - 46f,
            Color.WHITE,
            1f
        );

        float nextY =
            height - 98f;

        // Map.

        if (hasMap) {

            batch.draw(
                mapIcon,
                panelX + 5f,
                nextY,
                30f,
                30f
            );

            drawText(
                "MAP",
                panelX + 43f,
                nextY + 20f,
                Color.GOLD,
                0.85f
            );

            nextY -= 28f;
        }

        // Secret collectible.

        if (hasTreasure) {

            if (!hasMap) {

                nextY = height - 96f;
            }

            batch.draw(
                treasureIcon,
                panelX + 8f,
                nextY,
                24f,
                24f
            );

            drawText(
                "RELIC",
                panelX + 43f,
                nextY + 17f,
                Color.GOLD,
                0.75f
            );
        }
    }

    // =========================
    // WEAPON HUD
    // =========================

    private void renderWeapons(
        float height,
        int stageNumber
    ) {

        if (!bananaOwned
            && !acornOwned
            && stageNumber == 1) {

            return;
        }

        boolean showAcornSlot =
            stageNumber >= 2 || acornOwned;

        float panelWidth =
            showAcornSlot ? 104f : 61f;

        drawRect(
            PANEL_COLOR,
            8f,
            height - 114f,
            panelWidth,
            62f
        );

        renderWeaponSlot(
            bananaIcon,
            "BAN",
            bananaOwned,
            activeWeapon == WeaponType.BANANA,
            15f,
            height - 91f
        );

        if (showAcornSlot) {

            renderWeaponSlot(
                acornIcon,
                "NUT",
                acornOwned,
                activeWeapon == WeaponType.ACORN,
                58f,
                height - 91f
            );
        }

        String hint =
            bananaOwned && acornOwned
                ? "Q: Switch"
                : "SPACE";

        drawCentered(
            hint,
            8f,
            panelWidth,
            height - 99f,
            Color.WHITE,
            0.65f
        );
    }

    private void renderWeaponSlot(
        TextureRegion icon,
        String fallbackText,
        boolean owned,
        boolean active,
        float x,
        float y
    ) {

        drawRect(
            active
                ? ACTIVE_BORDER
                : INACTIVE_BORDER,

            x, y,

            38f, 38f
        );

        drawRect(
            SLOT_COLOR,
            x + 2f,
            y + 2f,
            34f,
            34f
        );

        if (icon != null) {

            batch.setColor(
                owned
                    ? Color.WHITE
                    : LOCKED_COLOR
            );

            float size = 30f;

            float iconWidth = size;
            float iconHeight = size;

            float ratio =
                (float) icon.getRegionWidth()
                    / icon.getRegionHeight();

            if (ratio > 1f) {

                iconHeight =
                    size / ratio;

            } else {

                iconWidth =
                    size * ratio;
            }

            batch.draw(
                icon,
                x + (38f - iconWidth) / 2f,
                y + (38f - iconHeight) / 2f,
                iconWidth,
                iconHeight
            );

            batch.setColor(Color.WHITE);

        } else {

            drawCentered(
                fallbackText,
                x,
                38f,
                y + 24f,
                owned
                    ? Color.WHITE
                    : LOCKED_COLOR,
                0.7f
            );
        }
    }

    // =========================
    // INTERACTION MESSAGE
    // =========================

    private float renderMessage(
        String message,
        float width
    ) {

        float panelWidth =
            Math.min(450f, width - 16f);

        float x =
            (width - panelWidth) / 2f;

        font.getData().setScale(0.85f);

        layout.setText(
            font,
            message,
            Color.WHITE,
            panelWidth - 16f,
            Align.center,
            true
        );

        float panelHeight =
            Math.max(
                28f,
                layout.height + 14f
            );

        drawRect(
            PANEL_COLOR,
            x,
            8f,
            panelWidth,
            panelHeight
        );

        font.draw(
            batch,
            layout,
            x + 8f,
            8f + panelHeight - 7f
        );

        return panelHeight;
    }

    // =========================
    // ACHIEVEMENT NOTIFICATION
    // =========================

    private void renderAchievement(
        float width,
        float y
    ) {

        float panelWidth = 270f;

        float x =
            (width - panelWidth) / 2f;

        drawRect(
            ACTIVE_BORDER,
            x,
            y,
            panelWidth,
            42f
        );

        drawRect(
            PANEL_COLOR,
            x + 2f,
            y + 2f,
            panelWidth - 4f,
            38f
        );

        batch.draw(
            treasureIcon,
            x + 8f,
            y + 5f,
            32f,
            32f
        );

        drawText(
            "Achievement Unlocked!",
            x + 47f,
            y + 32f,
            Color.GOLD,
            0.85f
        );

        drawText(
            "Hidden Treasure",
            x + 47f,
            y + 15f,
            Color.WHITE,
            0.75f
        );
    }

    // =========================
    // DRAWING HELPERS
    // =========================

    private void drawRect(
        Color color,
        float x,
        float y,
        float width,
        float height
    ) {

        batch.setColor(color);

        batch.draw(
            whiteTexture,
            x, y,
            width, height
        );

        batch.setColor(Color.WHITE);
    }

    private void drawText(
        String text,
        float x,
        float y,
        Color color,
        float scale
    ) {

        font.getData().setScale(scale);

        font.setColor(color);

        font.draw(
            batch,
            text,
            x,
            y
        );
    }

    private void drawCentered(
        String text,
        float x,
        float width,
        float y,
        Color color,
        float scale
    ) {

        font.getData().setScale(scale);

        font.setColor(color);

        layout.setText(
            font,
            text
        );

        font.draw(
            batch,
            layout,
            x + (width - layout.width) / 2f,
            y
        );
    }

    // =========================
    // WINDOW RESIZE
    // =========================

    public void resize(
        int width,
        int height
    ) {

        viewport.update(
            width,
            height,
            true
        );
    }

    // =========================
    // RESOURCE CLEANUP
    // =========================

    public void dispose() {

        setStats(null);

        itemSheet.dispose();

        fruitSheet.dispose();

        treasureSheet.dispose();

        whiteTexture.dispose();

        if (acornTexture != null) {

            acornTexture.dispose();
        }

        font.dispose();

        batch.dispose();
    }
}
