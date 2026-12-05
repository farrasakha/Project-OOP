package com.uiescape.frontend.player;

import java.util.ArrayList;
import java.util.List;

public class PlayerStats {

    public static final int MAX_LIVES = 3;
    public static final float INVULNERABILITY = 1.5f;

    // =========================
    // OBSERVER CONTRACTS
    // =========================

    public interface Listener {
        void onStatsChanged(PlayerStats stats);
    }

    public enum Event {

        COIN_COLLECTED,
        KEY_COLLECTED,
        KEY_USED,
        CHEST_OPENED,

        HEART_COLLECTED,
        DAMAGE_TAKEN,
        GAME_OVER,

        BANANA_UNLOCKED,
        ACORN_UNLOCKED,
        WEAPON_SWITCHED,

        MAP_ACQUIRED,
        SECRET_COLLECTIBLE_ACQUIRED,

        STAGE_COMPLETED
    }

    public interface EventListener {
        void onEvent(
            PlayerStats stats,
            Event event
        );
    }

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

    private boolean stageCompleted;

    private WeaponType activeWeapon =
        WeaponType.NONE;

    private float invulnerabilityTime;

    private final List<Listener> listeners =
        new ArrayList<>();

    private final List<EventListener> eventListeners =
        new ArrayList<>();

    public PlayerStats(int startingLives) {

        lives = Math.max(
            1,
            Math.min(MAX_LIVES, startingLives)
        );
    }

    // =========================
    // GENERAL OBSERVER SYSTEM
    // =========================

    public void addListener(Listener listener) {

        if (listener != null
            && !listeners.contains(listener)) {

            listeners.add(listener);

            listener.onStatsChanged(this);
        }
    }

    public void removeListener(Listener listener) {

        listeners.remove(listener);
    }

    // =========================
    // GAMEPLAY EVENT OBSERVER
    // =========================

    public void addEventListener(
        EventListener listener
    ) {

        if (listener != null
            && !eventListeners.contains(listener)) {

            eventListeners.add(listener);
        }
    }

    public void removeEventListener(
        EventListener listener
    ) {

        eventListeners.remove(listener);
    }

    private void notifyListeners(Event event) {

        for (Listener listener :
            new ArrayList<>(listeners)) {

            listener.onStatsChanged(this);
        }

        notifyEvent(event);
    }

    private void notifyEvent(Event event) {

        for (EventListener listener :
            new ArrayList<>(eventListeners)) {

            listener.onEvent(this, event);
        }
    }

    // =========================
    // UPDATE AND IMMUNITY
    // =========================

    public void update(float delta) {

        invulnerabilityTime = Math.max(
            0f,
            invulnerabilityTime - delta
        );
    }

    public boolean isInvulnerable() {

        return invulnerabilityTime > 0f;
    }

    // =========================
    // COIN SYSTEM
    // =========================

    public void addCoin() {

        coins++;

        notifyListeners(
            Event.COIN_COLLECTED
        );
    }

    // =========================
    // KEY SYSTEM
    // =========================

    public void addKey() {

        keys++;

        notifyListeners(
            Event.KEY_COLLECTED
        );
    }

    public boolean useKey() {

        if (keys <= 0) {

            return false;
        }

        keys--;

        notifyListeners(
            Event.KEY_USED
        );

        return true;
    }

    public boolean hasKey() {

        return keys > 0;
    }

    // =========================
    // CHEST EVENT
    // =========================

    public void notifyChestOpened() {

        notifyEvent(
            Event.CHEST_OPENED
        );
    }

    // =========================
    // HEALTH SYSTEM
    // =========================

    public boolean addLife() {

        if (isDead() || lives >= MAX_LIVES) {

            return false;
        }

        lives++;

        notifyListeners(
            Event.HEART_COLLECTED
        );

        return true;
    }

    public boolean takeDamage(int amount) {

        if (amount <= 0
            || isDead()
            || isInvulnerable()) {

            return false;
        }

        lives = Math.max(
            0,
            lives - amount
        );

        invulnerabilityTime =
            INVULNERABILITY;

        notifyListeners(
            Event.DAMAGE_TAKEN
        );

        if (isDead()) {

            notifyEvent(
                Event.GAME_OVER
            );
        }

        return true;
    }

    public boolean isDead() {

        return lives <= 0;
    }

    // =========================
    // WEAPON OWNERSHIP
    // =========================

    public void unlockBananaWeapon() {

        if (bananaWeapon) {

            return;
        }

        bananaWeapon = true;

        if (activeWeapon == WeaponType.NONE) {

            activeWeapon = WeaponType.BANANA;
        }

        notifyListeners(
            Event.BANANA_UNLOCKED
        );
    }

    public void unlockNutWeapon() {

        if (nutWeapon) {

            return;
        }

        nutWeapon = true;

        if (activeWeapon == WeaponType.NONE) {

            activeWeapon = WeaponType.ACORN;
        }

        notifyListeners(
            Event.ACORN_UNLOCKED
        );
    }

    public boolean canAttack() {

        return !isDead()
            && bananaWeapon;
    }

    public boolean canAttackWithNut() {

        return !isDead()
            && nutWeapon;
    }

    // =========================
    // ACTIVE WEAPON
    // =========================

    public WeaponType getActiveWeapon() {

        return activeWeapon;
    }

    public boolean switchWeapon() {

        if (isDead()
            || !bananaWeapon
            || !nutWeapon) {

            return false;
        }

        activeWeapon =
            activeWeapon == WeaponType.BANANA

                ? WeaponType.ACORN

                : WeaponType.BANANA;

        notifyListeners(
            Event.WEAPON_SWITCHED
        );

        return true;
    }

    public boolean canAttackWithActiveWeapon() {

        if (isDead()) {

            return false;
        }

        return switch (activeWeapon) {

            case BANANA -> bananaWeapon;

            case ACORN -> nutWeapon;

            case NONE -> false;
        };
    }

    // =========================
    // SECRET COLLECTIBLE
    // =========================

    public void unlockSecretCollectible() {

        if (secretCollectible) {

            return;
        }

        secretCollectible = true;

        notifyListeners(
            Event.SECRET_COLLECTIBLE_ACQUIRED
        );
    }

    // =========================
    // MAP EXCHANGE
    // =========================

    public boolean exchangeMap(int cost) {

        if (hasMap
            || cost <= 0
            || coins < cost) {

            return false;
        }

        coins -= cost;
        hasMap = true;

        notifyListeners(
            Event.MAP_ACQUIRED
        );

        return true;
    }

    // =========================
    // STAGE COMPLETION
    // =========================

    public boolean markStageCompleted() {

        if (stageCompleted || isDead()) {

            return false;
        }

        stageCompleted = true;

        notifyListeners(
            Event.STAGE_COMPLETED
        );

        return true;
    }

    public boolean isStageCompleted() {

        return stageCompleted;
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

        PlayerStats nextStats =
            new PlayerStats(lives);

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
    public boolean hasBananaWeapon() { return bananaWeapon; }
    public boolean hasNutWeapon() { return nutWeapon; }
    public boolean hasAcornWeapon() { return nutWeapon; }
    public boolean hasSecretCollectible() { return secretCollectible; }
    public boolean hasMap() { return hasMap; }
}
