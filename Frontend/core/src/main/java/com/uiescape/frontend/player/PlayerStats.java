package com.uiescape.frontend.player;

import java.util.ArrayList;
import java.util.List;

public class PlayerStats {

    // Observer untuk memperbarui HUD.
    public interface Listener {

        void onStatsChanged(PlayerStats stats);
    }

    // Pengaturan maksimal nyawa dan durasi immunity.
    public static final int MAX_LIVES = 3;
    public static final float INVULNERABILITY = 1.5f;

    // Data inventory player.
    private int lives;
    private int coins;
    private int keys;

    // Status kepemilikan senjata.
    private boolean bananaWeapon;
    private boolean nutWeapon;

    // Status kepemilikan collectible dan peta.
    private boolean secretCollectible;
    private boolean hasMap;

    // Durasi player kebal terhadap damage.
    private float invulnerabilityTime;

    private final List<Listener> listeners =
        new ArrayList<>();

    // Mengatur jumlah nyawa saat level dimulai.
    public PlayerStats(int startingLives) {

        lives = Math.max(
            1,
            Math.min(MAX_LIVES, startingLives)
        );
    }

    // =========================
    // OBSERVER SYSTEM
    // =========================

    // Menambahkan observer.
    public void addListener(Listener listener) {

        listeners.add(listener);
        listener.onStatsChanged(this);
    }

    // Menghapus observer.
    public void removeListener(Listener listener) {

        listeners.remove(listener);
    }

    // Memberi tahu observer jika data berubah.
    private void notifyListeners() {

        for (Listener listener : listeners) {

            listener.onStatsChanged(this);
        }
    }

    // =========================
    // UPDATE PLAYER STATS
    // =========================

    // Mengurangi durasi immunity setiap frame.
    public void update(float delta) {

        invulnerabilityTime = Math.max(
            0f,
            invulnerabilityTime - delta
        );
    }

    // =========================
    // COIN SYSTEM
    // =========================

    // Menambah coin ke inventory.
    public void addCoin() {

        coins++;
        notifyListeners();
    }

    // =========================
    // KEY SYSTEM
    // =========================

    // Menambah key ke inventory.
    public void addKey() {

        keys++;
        notifyListeners();
    }

    // Menggunakan satu key untuk membuka chest.
    public boolean useKey() {

        if (keys <= 0) {
            return false;
        }

        keys--;

        notifyListeners();

        return true;
    }

    // =========================
    // HEALTH SYSTEM
    // =========================

    // Memulihkan satu nyawa jika belum penuh.
    public boolean addLife() {

        if (lives >= MAX_LIVES) {
            return false;
        }

        lives++;

        notifyListeners();

        return true;
    }

    // Mengurangi nyawa saat terkena serangan.
    public boolean takeDamage(int amount) {

        if (amount <= 0
            || lives <= 0
            || invulnerabilityTime > 0f) {

            return false;
        }

        lives = Math.max(
            0,
            lives - amount
        );

        invulnerabilityTime = INVULNERABILITY;

        notifyListeners();

        return true;
    }

    // Memeriksa apakah player kehabisan nyawa.
    public boolean isDead() {

        return lives <= 0;
    }

    // =========================
    // WEAPON SYSTEM
    // =========================

    // Membuka akses senjata pisang.
    public void unlockBananaWeapon() {

        if (!bananaWeapon) {

            bananaWeapon = true;
            notifyListeners();
        }
    }

    // Membuka akses senjata kacang.
    public void unlockNutWeapon() {

        if (!nutWeapon) {

            nutWeapon = true;
            notifyListeners();
        }
    }

    // =========================
    // COLLECTIBLE SYSTEM
    // =========================

    // Menandai collectible rahasia telah diperoleh.
    public void unlockSecretCollectible() {

        if (!secretCollectible) {

            secretCollectible = true;

            notifyListeners();
        }
    }

    // =========================
    // MAP EXCHANGE SYSTEM
    // =========================

    // Menukar coin dengan item peta.
    public boolean exchangeMap(int cost) {

        if (hasMap
            || cost <= 0
            || coins < cost) {

            return false;
        }

        coins -= cost;
        hasMap = true;

        notifyListeners();

        return true;
    }

    // =========================
    // GETTERS
    // =========================

    public int getLives() {
        return lives;
    }

    public int getCoins() {
        return coins;
    }

    public int getKeys() {
        return keys;
    }

    public boolean hasKey() {
        return keys > 0;
    }

    public boolean hasBananaWeapon() {
        return bananaWeapon;
    }

    public boolean hasNutWeapon() {
        return nutWeapon;
    }

    public boolean hasSecretCollectible() {
        return secretCollectible;
    }

    public boolean hasMap() {
        return hasMap;
    }

    public boolean isInvulnerable() {
        return invulnerabilityTime > 0f;
    }
}
