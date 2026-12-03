package com.uiescape.frontend.level;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import com.uiescape.frontend.items.Coin;
import com.uiescape.frontend.items.Key;
import com.uiescape.frontend.items.Chest;

public class InteractionMediator {

    // Penghubung dengan sistem inventory player.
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
    }

    // Menyimpan jenis dan posisi reward.
    private static class RewardDrop {

        final Level.ChestReward reward;
        final Rectangle bounds;

        RewardDrop(
            Level.ChestReward reward,
            Rectangle bounds
        ) {
            this.reward = reward;
            this.bounds = bounds;
        }
    }

    private final Level level;
    private final Inventory inventory;

    // Menyimpan seluruh reward yang belum diambil.
    private final Array<RewardDrop> drops =
        new Array<>();

    private float animationTime;
    private float messageTimer;

    private String message = "";

    public InteractionMediator(
        Level level,
        Inventory inventory
    ) {
        this.level = level;
        this.inventory = inventory;
    }

    // =========================
    // UPDATE INTERACTION
    // =========================

    // Memperbarui seluruh interaksi player.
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

        collectCoins(playerBounds);
        collectKeys(playerBounds);

        if (interactPressed) {
            interact(playerBounds);
        }

        collectDrops(playerBounds);
    }

    // =========================
    // COLLECT COINS
    // =========================

    // Mengambil coin ketika disentuh player.
    private void collectCoins(
        Rectangle playerBounds
    ) {

        for (Coin coin : level.getCoins()) {

            if (!coin.isCollected()
                && playerBounds.overlaps(
                coin.getBounds()
            )) {

                coin.collect();
                inventory.addCoin();
            }
        }
    }

    // =========================
    // COLLECT KEYS
    // =========================

    // Mengambil key ketika disentuh player.
    private void collectKeys(
        Rectangle playerBounds
    ) {

        for (Key key : level.getKeys()) {

            if (!key.isCollected()
                && playerBounds.overlaps(
                key.getBounds()
            )) {

                key.collect();
                inventory.addKey();
            }
        }
    }

    // =========================
    // INTERACTION
    // =========================

    // Menangani interaksi menggunakan tombol E.
    private void interact(
        Rectangle playerBounds
    ) {

        // Interaksi dengan exchange table.
        if (playerBounds.overlaps(
            level.getExchangeTable()
        )) {

            exchangeMap();
            return;
        }

        // Mencari chest yang berada dekat player.
        for (Chest chest : level.getChests()) {

            if (chest.isOpened()) {
                continue;
            }

            if (!playerBounds.overlaps(
                chest.getInteractionBounds()
            )) {
                continue;
            }

            // Mengabaikan chest tanpa reward.
            if (level.getChestReward(chest)
                == Level.ChestReward.NONE) {

                continue;
            }

            openChest(chest, playerBounds);
            return;
        }
    }

    // =========================
    // CHEST SYSTEM
    // =========================

    // Membuka chest tanpa syarat urutan.
    private void openChest(
        Chest chest,
        Rectangle playerBounds
    ) {

        // Mencegah chest dibuka dua kali.
        if (chest.isOpened()) {
            return;
        }

        // Mengambil jenis reward chest.
        Level.ChestReward reward =
            level.getChestReward(chest);

        if (reward == Level.ChestReward.NONE) {
            return;
        }

        // Setiap chest membutuhkan satu key.
        if (!inventory.useKey()) {

            showMessage("Butuh 1 key!");
            return;
        }

        chest.open();

        // Memunculkan reward di sekitar chest.
        createDrop(
            chest,
            reward,
            playerBounds
        );

        // Menampilkan pesan sesuai reward.
        switch (reward) {

            case BANANA:

                showMessage(
                    "Ambil pisang di dekat peti!"
                );

                break;

            case NUT:

                showMessage(
                    "Nut Weapon ditemukan!"
                );

                break;

            case HEART:

                showMessage(
                    "Heart ditemukan!"
                );

                break;

            case COLLECTIBLE:

                showMessage(
                    "Item rahasia ditemukan!"
                );

                break;

            default:
                break;
        }
    }

    // =========================
    // CREATE REWARD DROP
    // =========================

    // Membuat reward di sekitar chest.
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

        // Level 2 mencari lokasi bebas collision.
        if (level.isLevelTwo()) {

            dropBounds = findDropPosition(
                chest,
                playerBounds
            );
        }

        drops.add(new RewardDrop(
            reward,
            dropBounds
        ));
    }

    // Mencari posisi reward yang tidak menabrak obstacle.
    private Rectangle findDropPosition(
        Chest chest,
        Rectangle playerBounds
    ) {

        float x = chest.getX();
        float y = chest.getY();

        Rectangle[] candidates = {

            // Di bawah chest.
            new Rectangle(
                x + 3f, y - 11f, 10f, 10f
            ),

            // Di sebelah kiri chest.
            new Rectangle(
                x - 12f, y + 3f, 10f, 10f
            ),

            // Di sebelah kanan chest.
            new Rectangle(
                x + 26f, y + 3f, 10f, 10f
            ),

            // Di atas chest.
            new Rectangle(
                x + 3f, y + 26f, 10f, 10f
            )
        };

        // Memilih posisi yang tidak terhalang.
        for (Rectangle candidate : candidates) {

            if (isInsideMap(candidate)
                && !level.hitsObstacle(candidate)) {

                return candidate;
            }
        }

        // Posisi cadangan jika semua sisi terhalang.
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

    // Memastikan reward tidak keluar dari map.
    private boolean isInsideMap(Rectangle bounds) {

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

    // Menukar coin dengan peta.
    private void exchangeMap() {

        if (inventory.hasMap()) {

            showMessage(
                "Kamu sudah memiliki peta!"
            );

            return;
        }

        if (inventory.exchangeMap(
            level.getCoinCost()
        )) {

            showMessage(
                "Peta berhasil didapat!"
            );

        } else {

            showMessage(
                "Butuh "
                    + level.getCoinCost()
                    + " koin!"
            );
        }
    }

    // =========================
    // COLLECT CHEST DROPS
    // =========================

    // Mengambil reward yang disentuh player.
    private void collectDrops(
        Rectangle playerBounds
    ) {

        // Iterasi terbalik agar item aman dihapus.
        for (int i = drops.size - 1; i >= 0; i--) {

            RewardDrop drop = drops.get(i);

            if (!playerBounds.overlaps(drop.bounds)) {
                continue;
            }

            boolean collected = false;

            switch (drop.reward) {

                case BANANA:

                    inventory.unlockBananaWeapon();

                    showMessage(
                        "Senjata pisang didapat!"
                    );

                    collected = true;

                    break;

                case NUT:

                    inventory.unlockNutWeapon();

                    showMessage(
                        "Nut Weapon didapat!"
                    );

                    collected = true;

                    break;

                case HEART:

                    // Heart tetap ada jika nyawa penuh.
                    if (inventory.addLife()) {

                        showMessage(
                            "Nyawa bertambah!"
                        );

                        collected = true;

                    } else {

                        showMessage(
                            "Nyawa masih penuh!"
                        );
                    }

                    break;

                case COLLECTIBLE:

                    inventory.unlockSecretCollectible();

                    showMessage(
                        "Achievement: Hidden Treasure!"
                    );

                    messageTimer = 4f;

                    collected = true;

                    break;

                default:
                    break;
            }

            // Menghapus reward yang sudah diambil.
            if (collected) {

                drops.removeIndex(i);
            }
        }
    }

    // =========================
    // FINISH CONDITION
    // =========================

    // Memeriksa syarat penyelesaian level.
    public boolean checkFinish(
        Rectangle playerBounds,
        boolean monkeyStunned
    ) {

        if (!playerBounds.overlaps(
            level.getExit()
        )) {

            return false;
        }

        // Player harus memiliki peta.
        if (!inventory.hasMap()) {

            showMessage(
                "Butuh peta untuk keluar!"
            );

            return false;
        }

        // Syarat musuh sementara menggunakan sistem lama.
        if (!monkeyStunned) {

            showMessage(
                "Buat monyet stun terlebih dahulu!"
            );

            return false;
        }

        return true;
    }

    // =========================
    // RENDER CHEST DROPS
    // =========================

    // Menampilkan reward dengan animasi naik turun.
    public void renderDrops(
        SpriteBatch batch,
        TextureRegion bananaImage
    ) {

        float bounce =
            MathUtils.sin(
                animationTime * 4f
            ) * 2f;

        for (RewardDrop drop : drops) {

            TextureRegion image = null;

            // Memilih gambar sesuai jenis reward.
            switch (drop.reward) {

                case BANANA:

                    image = bananaImage;
                    break;

                case NUT:

                    image = level.getNutImage();
                    break;

                case HEART:

                    image = level.getHeartImage();
                    break;

                case COLLECTIBLE:

                    image = level.getCollectibleImage();
                    break;

                default:
                    break;
            }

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
    // INTERACTION MESSAGE
    // =========================

    // Menampilkan pesan interaksi sementara.
    private void showMessage(String text) {

        message = text;
        messageTimer = 2f;
    }

    // Menentukan pesan yang ditampilkan pada HUD.
    public String getMessage(
        Rectangle playerBounds
    ) {

        if (messageTimer > 0f) {
            return message;
        }

        // Petunjuk penukaran coin.
        if (playerBounds.overlaps(
            level.getExchangeTable()
        ) && !inventory.hasMap()) {

            return "E: Tukar "
                + level.getCoinCost()
                + " koin dengan peta";
        }

        // Petunjuk membuka chest tanpa nomor.
        for (Chest chest : level.getChests()) {

            if (chest.isOpened()) {
                continue;
            }

            if (!playerBounds.overlaps(
                chest.getInteractionBounds()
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
