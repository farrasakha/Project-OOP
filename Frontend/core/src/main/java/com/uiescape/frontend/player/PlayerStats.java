package com.uiescape.frontend.player;

import com.uiescape.frontend.level.MapKeys;

import java.util.ArrayList;
import java.util.List;

public class PlayerStats {

    public static final int MAX_LIVES = 3;
    public static final float INVULNERABILITY = 1.5f;

    // =========================
    // OBSERVER CONTRACT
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
        MAP_PICKUP_COLLECTED,
        SECRET_COLLECTIBLE_ACQUIRED,

        STAGE_COMPLETED
    }

    public interface EventListener {
        void onEvent(PlayerStats stats, Event event);
    }

    private final List<Listener> listeners =
        new ArrayList<>();

    private final List<EventListener> eventListeners =
        new ArrayList<>();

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

    // Level 3 map collection.
    private int collectedMaps;

    private boolean stageCompleted;

    private WeaponType activeWeapon =
        WeaponType.NONE;

    private float invulnerabilityTime;

    // =========================
    // CONSTRUCTOR
    // =========================

    public PlayerStats(int startingLives) {

        lives = Math.max(
            1,
            Math.min(MAX_LIVES, startingLives)
        );
    }

    // =========================
    // OBSERVER PATTERN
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

    public void addEventListener(EventListener listener) {

        if (listener != null
            && !eventListeners.contains(listener)) {

            eventListeners.add(listener);
        }
    }

    public void removeEventListener(EventListener listener) {
        eventListeners.remove(listener);
    }

    private void notifyListeners(Event event) {

        for (Listener listener : new ArrayList<>(listeners)) {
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
            invulnerabilityTime - Math.max(0f, delta)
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

        notifyListeners(Event.COIN_COLLECTED);
    }

    // =========================
    // KEY SYSTEM
    // =========================

    public void addKey() {

        keys++;

        notifyListeners(Event.KEY_COLLECTED);
    }

    public boolean useKey() {

        if (keys <= 0) {
            return false;
        }

        keys--;

        notifyListeners(Event.KEY_USED);

        return true;
    }

    public boolean hasKey() {
        return keys > 0;
    }

    public void notifyChestOpened() {
        notifyEvent(Event.CHEST_OPENED);
    }

    // =========================
    // HEALTH SYSTEM
    // =========================

    public boolean addLife() {

        if (isDead() || lives >= MAX_LIVES) {
            return false;
        }

        lives++;

        notifyListeners(Event.HEART_COLLECTED);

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

        invulnerabilityTime = INVULNERABILITY;

        notifyListeners(Event.DAMAGE_TAKEN);

        if (isDead()) {
            notifyEvent(Event.GAME_OVER);
        }

        return true;
    }

    public boolean isDead() {
        return lives <= 0;
    }

    // =========================
    // BANANA WEAPON
    // =========================

    public void unlockBananaWeapon() {

        if (bananaWeapon) {
            return;
        }

        bananaWeapon = true;

        if (activeWeapon == WeaponType.NONE) {
            activeWeapon = WeaponType.BANANA;
        }

        notifyListeners(Event.BANANA_UNLOCKED);
    }

    public boolean hasBananaWeapon() {
        return bananaWeapon;
    }

    public boolean canAttack() {
        return !isDead() && bananaWeapon;
    }

    // =========================
    // ACORN WEAPON
    // =========================

    public void unlockNutWeapon() {

        if (nutWeapon) {
            return;
        }

        nutWeapon = true;

        if (activeWeapon == WeaponType.NONE) {
            activeWeapon = WeaponType.ACORN;
        }

        notifyListeners(Event.ACORN_UNLOCKED);
    }

    public boolean hasNutWeapon() {
        return nutWeapon;
    }

    public boolean hasAcornWeapon() {
        return nutWeapon;
    }

    public boolean canAttackWithNut() {
        return !isDead() && nutWeapon;
    }

    // =========================
    // ACTIVE WEAPON SYSTEM
    // =========================

    public WeaponType getActiveWeapon() {
        return activeWeapon;
    }

    public boolean canAttackWithActiveWeapon() {

        return !isDead()
            && !stageCompleted
            && switch (activeWeapon) {

            case BANANA -> bananaWeapon;

            case ACORN -> nutWeapon;

            case NONE -> false;
        };
    }

    public boolean switchWeapon() {

        if (!bananaWeapon
            || !nutWeapon
            || isDead()
            || stageCompleted) {

            return false;
        }

        activeWeapon =
            activeWeapon == WeaponType.BANANA
                ? WeaponType.ACORN
                : WeaponType.BANANA;

        notifyListeners(Event.WEAPON_SWITCHED);

        return true;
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

    public boolean hasSecretCollectible() {
        return secretCollectible;
    }

    // =========================
    // MAP EXCHANGE: LEVEL 1 & 2
    // =========================

    public boolean exchangeMap(int cost) {

        if (hasMap
            || cost <= 0
            || coins < cost) {

            return false;
        }

        coins -= cost;

        hasMap = true;

        notifyListeners(Event.MAP_ACQUIRED);

        return true;
    }

    public boolean hasMap() {
        return hasMap;
    }

    // =========================
    // MAP PICKUPS: LEVEL 3
    // =========================

    public boolean collectMapPickup() {

        if (isDead()
            || stageCompleted
            || collectedMaps >= MapKeys.REQUIRED_MAP_PICKUPS) {

            return false;
        }

        collectedMaps++;

        notifyListeners(
            Event.MAP_PICKUP_COLLECTED
        );

        return true;
    }

    public int getCollectedMaps() {
        return collectedMaps;
    }

    public boolean hasCollectedAllMaps() {

        return collectedMaps
            >= MapKeys.REQUIRED_MAP_PICKUPS;
    }

    // =========================
    // STAGE COMPLETION
    // =========================

    public boolean markStageCompleted() {

        if (stageCompleted || isDead()) {
            return false;
        }

        stageCompleted = true;

        notifyListeners(Event.STAGE_COMPLETED);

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

    public int getLives() {
        return lives;
    }

    public int getCoins() {
        return coins;
    }

    public int getKeys() {
        return keys;
    }
}
