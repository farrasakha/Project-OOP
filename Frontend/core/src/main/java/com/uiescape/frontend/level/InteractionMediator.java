package com.uiescape.frontend.level;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import com.uiescape.frontend.items.Coin;
import com.uiescape.frontend.items.Key;
import com.uiescape.frontend.items.Chest;
import com.uiescape.frontend.items.MapPickup;

public class InteractionMediator {

    // =========================
    // INVENTORY INTERFACE
    // =========================

    public interface Inventory {

        void addCoin();

        void addKey();

        boolean useKey();

        boolean addLife();

        void unlockBananaWeapon();

        void unlockNutWeapon();

        void unlockSecretCollectible();

        boolean hasMap();

        boolean exchangeMap(int cost);

        int getCoins();

        void chestOpened();

        // Level 3.
        boolean collectMapPickup();

        int getCollectedMaps();

        boolean hasCollectedAllMaps();
    }

    // =========================
    // REWARD MODEL
    // =========================

    private static final class RewardDrop {

        private final Level.ChestReward reward;
        private final Rectangle bounds;

        private RewardDrop(
            Level.ChestReward reward,
            Rectangle bounds
        ) {

            this.reward = reward;
            this.bounds = bounds;
        }
    }

    // =========================
    // GAMEPLAY COMPONENTS
    // =========================

    private final Level level;
    private final Inventory inventory;

    private final Array<RewardDrop> drops =
        new Array<>();

    private final Array<Rectangle> coinBounds =
        new Array<>();

    private final Array<Rectangle> keyBounds =
        new Array<>();

    private final Array<Rectangle> chestBounds =
        new Array<>();

    private final Rectangle exchangeBounds;
    private final Rectangle exitBounds;

    private float animationTime;
    private float messageTimer;

    private String message = "";

    // =========================
    // CONSTRUCTOR
    // =========================

    public InteractionMediator(
        Level level,
        Inventory inventory
    ) {

        this.level = level;
        this.inventory = inventory;

        exchangeBounds = level.getExchangeTable();
        exitBounds = level.getExit();

        for (Coin coin : level.getCoins()) {
            coinBounds.add(coin.getBounds());
        }

        for (Key key : level.getKeys()) {
            keyBounds.add(key.getBounds());
        }

        for (Chest chest : level.getChests()) {
            chestBounds.add(
                chest.getInteractionBounds()
            );
        }
    }

    // =========================
    // UPDATE INTERACTION
    // =========================

    public void update(
        Rectangle playerBounds,
        boolean interactPressed,
        float delta
    ) {

        animationTime += delta;

        messageTimer = Math.max(
            0f,
            messageTimer - delta
        );

        // Level 3 only uses map pickups.

        if (level.isLevelThree()) {

            collectMapPickups(playerBounds);

            return;
        }

        // Existing Level 1 and Level 2 mechanics.

        collectCoins(playerBounds);

        collectKeys(playerBounds);

        if (interactPressed) {
            interact(playerBounds);
        }

        collectDrops(playerBounds);
    }

    // =========================
    // LEVEL 3 MAP COLLECTION
    // =========================

    private void collectMapPickups(
        Rectangle playerBounds
    ) {

        for (MapPickup pickup : level.getMapPickups()) {

            if (pickup.isCollected()) {
                continue;
            }

            if (!playerBounds.overlaps(
                pickup.getBounds()
            )) {

                continue;
            }

            if (inventory.collectMapPickup()) {

                pickup.collect();

                showMessage(
                    "Peta "
                        + inventory.getCollectedMaps()
                        + "/"
                        + MapKeys.REQUIRED_MAP_PICKUPS
                        + " terkumpul!"
                );
            }
        }
    }

    // =========================
    // COIN COLLECTION
    // =========================

    private void collectCoins(
        Rectangle playerBounds
    ) {

        for (int i = 0;
             i < level.getCoins().size;
             i++) {

            Coin coin = level.getCoins().get(i);

            if (!coin.isCollected()
                && playerBounds.overlaps(
                coinBounds.get(i)
            )) {

                coin.collect();

                inventory.addCoin();
            }
        }
    }

    // =========================
    // KEY COLLECTION
    // =========================

    private void collectKeys(
        Rectangle playerBounds
    ) {

        for (int i = 0;
             i < level.getKeys().size;
             i++) {

            Key key = level.getKeys().get(i);

            if (!key.isCollected()
                && playerBounds.overlaps(
                keyBounds.get(i)
            )) {

                key.collect();

                inventory.addKey();
            }
        }
    }

    // =========================
    // MANUAL INTERACTION
    // =========================

    private void interact(
        Rectangle playerBounds
    ) {

        // Exchange table has priority.

        if (exchangeBounds != null
            && playerBounds.overlaps(exchangeBounds)) {

            exchangeMap();

            return;
        }

        // Find unopened chest.

        for (int i = 0;
             i < level.getChests().size;
             i++) {

            Chest chest = level.getChests().get(i);

            if (chest.isOpened()) {
                continue;
            }

            if (!playerBounds.overlaps(
                chestBounds.get(i)
            )) {

                continue;
            }

            if (level.getChestReward(chest)
                == Level.ChestReward.NONE) {

                continue;
            }

            openChest(chest, playerBounds);

            return;
        }
    }

    // =========================
    // OPEN CHEST
    // =========================

    private void openChest(
        Chest chest,
        Rectangle playerBounds
    ) {

        if (chest.isOpened()) {
            return;
        }

        Level.ChestReward reward =
            level.getChestReward(chest);

        if (reward == Level.ChestReward.NONE) {
            return;
        }

        if (!inventory.useKey()) {

            showMessage("Butuh 1 key!");

            return;
        }

        chest.open();

        inventory.chestOpened();

        createDrop(
            chest,
            reward,
            playerBounds
        );

        switch (reward) {

            case BANANA ->
                showMessage(
                    "Ambil pisang di dekat peti!"
                );

            case NUT ->
                showMessage(
                    "Acorn Weapon ditemukan!"
                );

            case HEART ->
                showMessage(
                    "Heart ditemukan!"
                );

            case COLLECTIBLE ->
                showMessage(
                    "Item rahasia ditemukan!"
                );

            default -> {
            }
        }
    }

    // =========================
    // CREATE CHEST REWARD
    // =========================

    private void createDrop(
        Chest chest,
        Level.ChestReward reward,
        Rectangle playerBounds
    ) {

        Rectangle dropBounds = new Rectangle(
            chest.getX() + 3f,
            Math.max(3f, chest.getY() - 11f),
            10f,
            10f
        );

        if (level.isLevelTwo()
            || !isInsideMap(dropBounds)
            || level.hitsObstacle(dropBounds)) {

            dropBounds = findDropPosition(
                chest,
                playerBounds
            );
        }

        drops.add(
            new RewardDrop(reward, dropBounds)
        );
    }

    private Rectangle findDropPosition(
        Chest chest,
        Rectangle playerBounds
    ) {

        float x = chest.getX();
        float y = chest.getY();

        Rectangle[] candidates = {

            // Below chest.
            new Rectangle(
                x + 3f, y - 11f, 10f, 10f
            ),

            // Left of chest.
            new Rectangle(
                x - 12f, y + 3f, 10f, 10f
            ),

            // Right of chest.
            new Rectangle(
                x + 26f, y + 3f, 10f, 10f
            ),

            // Above chest.
            new Rectangle(
                x + 3f, y + 26f, 10f, 10f
            )
        };

        for (Rectangle candidate : candidates) {

            if (isInsideMap(candidate)
                && !level.hitsObstacle(candidate)) {

                return candidate;
            }
        }

        float dropX = MathUtils.clamp(
            playerBounds.x,
            0f,
            Math.max(
                0f,
                level.getWorldWidth() - 10f
            )
        );

        float dropY = MathUtils.clamp(
            playerBounds.y,
            0f,
            Math.max(
                0f,
                level.getWorldHeight() - 10f
            )
        );

        return new Rectangle(
            dropX,
            dropY,
            10f,
            10f
        );
    }

    private boolean isInsideMap(
        Rectangle bounds
    ) {

        return bounds.x >= 0f

            && bounds.y >= 0f

            && bounds.x + bounds.width
            <= level.getWorldWidth()

            && bounds.y + bounds.height
            <= level.getWorldHeight();
    }

    // =========================
    // EXCHANGE COINS FOR MAP
    // =========================

    private void exchangeMap() {

        if (inventory.hasMap()) {

            showMessage(
                "Kamu sudah memiliki peta!"
            );

            return;
        }

        int cost = level.getCoinCost();

        if (cost <= 0) {

            showMessage(
                "Konfigurasi coin belum valid!"
            );

            return;
        }

        if (inventory.exchangeMap(cost)) {

            showMessage(
                "Peta berhasil didapat!"
            );

            return;
        }

        int remaining = Math.max(
            0,
            cost - inventory.getCoins()
        );

        showMessage(
            "Kurang " + remaining + " koin!"
        );
    }

    // =========================
    // COLLECT CHEST REWARDS
    // =========================

    private void collectDrops(
        Rectangle playerBounds
    ) {

        for (int i = drops.size - 1;
             i >= 0;
             i--) {

            RewardDrop drop = drops.get(i);

            if (!playerBounds.overlaps(
                drop.bounds
            )) {

                continue;
            }

            boolean collected = false;

            switch (drop.reward) {

                case BANANA -> {

                    inventory.unlockBananaWeapon();

                    showMessage(
                        "Banana didapat! SPACE"
                    );

                    collected = true;
                }

                case NUT -> {

                    inventory.unlockNutWeapon();

                    showMessage(
                        "Acorn didapat! Q: ganti senjata"
                    );

                    collected = true;
                }

                case HEART -> {

                    if (inventory.addLife()) {

                        showMessage(
                            "Nyawa bertambah!"
                        );

                        collected = true;

                    } else if (messageTimer <= 0f) {

                        showMessage(
                            "Nyawa masih penuh!"
                        );
                    }
                }

                case COLLECTIBLE -> {

                    inventory.unlockSecretCollectible();

                    showMessage(
                        "Achievement: Hidden Treasure!"
                    );

                    messageTimer = 4f;

                    collected = true;
                }

                default -> {
                }
            }

            if (collected) {
                drops.removeIndex(i);
            }
        }
    }

    // =========================
    // LEVEL FINISH CONDITION
    // =========================

    public boolean checkFinish(
        Rectangle playerBounds,
        boolean monkeyStunned
    ) {

        // Level 3 has no exit.
        // Collecting three maps completes the stage.

        if (level.isLevelThree()) {

            return inventory.hasCollectedAllMaps();
        }

        // Level 1 and Level 2 require an exit.

        if (exitBounds == null
            || !playerBounds.overlaps(exitBounds)) {

            return false;
        }

        if (!inventory.hasMap()) {

            showMessage(
                "Butuh peta untuk keluar!"
            );

            return false;
        }

        // Monkey stun is only required in Level 1.

        if (level.getStageIndex() == 0
            && !monkeyStunned) {

            showMessage(
                "Buat monyet stun terlebih dahulu!"
            );

            return false;
        }

        return true;
    }

    // =========================
    // RENDER REWARD DROPS
    // =========================

    public void renderDrops(
        SpriteBatch batch,
        TextureRegion bananaImage
    ) {

        float bounce =
            MathUtils.sin(animationTime * 4f) * 2f;

        for (RewardDrop drop : drops) {

            TextureRegion image =
                switch (drop.reward) {

                    case BANANA ->
                        bananaImage;

                    case NUT ->
                        level.getNutImage();

                    case HEART ->
                        level.getHeartImage();

                    case COLLECTIBLE ->
                        level.getCollectibleImage();

                    default ->
                        null;
                };

            if (image != null) {

                batch.draw(
                    image,
                    drop.bounds.x,
                    drop.bounds.y + bounce,
                    drop.bounds.width,
                    drop.bounds.height
                );
            }
        }
    }

    // =========================
    // INTERACTION MESSAGES
    // =========================

    private void showMessage(String text) {

        message = text;

        messageTimer = 2f;
    }

    public String getMessage(
        Rectangle playerBounds
    ) {

        if (messageTimer > 0f) {
            return message;
        }

        // Level 3 objective.

        if (level.isLevelThree()) {

            return "Hindari biawak dan kumpulkan 3 peta!";
        }

        // Exchange table hint.

        if (exchangeBounds != null
            && playerBounds.overlaps(exchangeBounds)
            && !inventory.hasMap()) {

            return "E: Tukar koin ("
                + inventory.getCoins()
                + "/"
                + level.getCoinCost()
                + ")";
        }

        // Chest interaction hint.

        for (int i = 0;
             i < level.getChests().size;
             i++) {

            Chest chest = level.getChests().get(i);

            if (chest.isOpened()) {
                continue;
            }

            if (!playerBounds.overlaps(
                chestBounds.get(i)
            )) {

                continue;
            }

            if (level.getChestReward(chest)
                == Level.ChestReward.NONE) {

                continue;
            }

            return "E: Buka peti";
        }

        return "";
    }
}
