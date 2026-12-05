package com.uiescape.frontend.player;

import java.util.ArrayList;
import java.util.List;

public class PlayerStats {

    public interface Listener {
        void onStatsChanged(PlayerStats stats);
    }

    public static final int MAX_LIVES = 3;
    public static final float INVULNERABILITY = 1.5f;

    // =========================
    // PLAYER DATA
    // =========================

    private int lives;
    private int coins;
    private int keys;

    private boolean bananaWeapon;
    private boolean nutWeapon;
    private boolean secretCollectible;
    private boolean hasMap;

    private WeaponType activeWeapon = WeaponType.NONE;

    private float invulnerabilityTime;

    private final List<Listener> listeners =
        new ArrayList<>();

    public PlayerStats(int startingLives) {
        lives = Math.max(1, Math.min(MAX_LIVES, startingLives));
    }

    // =========================
    // OBSERVER SYSTEM
    // =========================

    public void addListener(Listener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
            listener.onStatsChanged(this);
        }
    }

    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (Listener listener : new ArrayList<>(listeners)) {
            listener.onStatsChanged(this);
        }
    }

    // =========================
    // UPDATE
    // =========================

    public void update(float delta) {
        invulnerabilityTime = Math.max(0f, invulnerabilityTime - delta);
    }

    // =========================
    // COIN SYSTEM
    // =========================

    public void addCoin() {
        coins++;
        notifyListeners();
    }

    // =========================
    // KEY SYSTEM
    // =========================

    public void addKey() {
        keys++;
        notifyListeners();
    }

    public boolean useKey() {
        if (keys <= 0) { return false; }
        keys--;
        notifyListeners();
        return true;
    }

    // =========================
    // HEALTH SYSTEM
    // =========================

    public boolean addLife() {
        if (isDead() || lives >= MAX_LIVES) { return false; }
        lives++;
        notifyListeners();
        return true;
    }

    public boolean takeDamage(int amount) {
        if (amount <= 0 || isDead() || isInvulnerable()) {
            return false;
        }

        lives = Math.max(0, lives - amount);
        invulnerabilityTime = INVULNERABILITY;
        notifyListeners();
        return true;
    }

    public boolean isDead() {
        return lives <= 0;
    }

    // =========================
    // WEAPON OWNERSHIP
    // =========================

    public void unlockBananaWeapon() {
        if (bananaWeapon) { return; }
        bananaWeapon = true;

        if (activeWeapon == WeaponType.NONE) {
            activeWeapon = WeaponType.BANANA;
        }
        notifyListeners();
    }

    public void unlockNutWeapon() {
        if (nutWeapon) { return; }
        nutWeapon = true;

        if (activeWeapon == WeaponType.NONE) {
            activeWeapon = WeaponType.ACORN;
        }
        notifyListeners();
    }

    // Preserve existing compatibility.
    public boolean canAttack() {
        return !isDead() && bananaWeapon;
    }

    public boolean canAttackWithNut() {
        return !isDead() && nutWeapon;
    }

    // =========================
    // ACTIVE WEAPON
    // =========================

    public WeaponType getActiveWeapon() {
        return activeWeapon;
    }

    public boolean switchWeapon() {
        if (isDead() || !bananaWeapon || !nutWeapon) {
            return false;
        }

        activeWeapon =
            activeWeapon == WeaponType.BANANA
                ? WeaponType.ACORN
                : WeaponType.BANANA;

        notifyListeners();

        return true;
    }

    public boolean canAttackWithActiveWeapon() {
        if (isDead()) { return false; }

        return switch (activeWeapon) {
            case BANANA -> bananaWeapon;
            case ACORN -> nutWeapon;
            case NONE -> false;
        };

    }

    // =========================
    // COLLECTIBLE SYSTEM
    // =========================

    public void unlockSecretCollectible() {
        if (secretCollectible) { return; }
        secretCollectible = true;
        notifyListeners();
    }

    // =========================
    // MAP EXCHANGE
    // =========================

    public boolean exchangeMap(int cost) {
        if (hasMap || cost <= 0 || coins < cost) {
            return false;
        }
        coins -= cost;
        hasMap = true;
        notifyListeners();

        return true;
    }

    // =========================
    // STAGE TRANSITION
    // =========================

    public PlayerStats createNextStageStats() {

        if (isDead()) {
            throw new IllegalStateException(
                "Dead player cannot advance to the next stage"
            );
        }

        PlayerStats nextStats = new PlayerStats(lives);

        if (hasBananaWeapon()) {
            nextStats.unlockBananaWeapon();
        }

        return nextStats;
    }

    // =========================
    // GETTERS
    // =========================

    public int getLives() { return lives; }
    public int getCoins() { return coins; }
    public int getKeys() { return keys; }
    public boolean hasKey() { return keys > 0; }
    public boolean hasBananaWeapon() { return bananaWeapon; }
    public boolean hasNutWeapon() { return nutWeapon; }
    public boolean hasAcornWeapon() { return nutWeapon; }
    public boolean hasSecretCollectible() { return secretCollectible; }
    public boolean hasMap() { return hasMap; }
    public boolean isInvulnerable() { return invulnerabilityTime > 0f; }
}
