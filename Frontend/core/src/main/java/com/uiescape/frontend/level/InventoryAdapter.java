package com.uiescape.frontend.level;

import com.uiescape.frontend.player.PlayerStats;

public class InventoryAdapter
    implements InteractionMediator.Inventory {

    private final PlayerStats stats;

    public InventoryAdapter(PlayerStats stats) {
        this.stats = stats;
    }

    @Override
    public void addCoin() {
        stats.addCoin();
    }

    @Override
    public void addKey() {
        stats.addKey();
    }

    @Override
    public boolean useKey() {
        return stats.useKey();
    }

    @Override
    public boolean addLife() {
        return stats.addLife();
    }

    @Override
    public void unlockBananaWeapon() {
        stats.unlockBananaWeapon();
    }

    @Override
    public void unlockNutWeapon() {
        stats.unlockNutWeapon();
    }

    @Override
    public void unlockSecretCollectible() {
        stats.unlockSecretCollectible();
    }

    @Override
    public boolean hasMap() {
        return stats.hasMap();
    }

    @Override
    public boolean exchangeMap(int cost) {
        return stats.exchangeMap(cost);
    }

    @Override
    public int getCoins() {
        return stats.getCoins();
    }

    @Override
    public void chestOpened() {
        stats.notifyChestOpened();
    }

    // =========================
    // LEVEL 3 MAP PICKUPS
    // =========================

    @Override
    public boolean collectMapPickup() {
        return stats.collectMapPickup();
    }

    @Override
    public int getCollectedMaps() {
        return stats.getCollectedMaps();
    }

    @Override
    public boolean hasCollectedAllMaps() {
        return stats.hasCollectedAllMaps();
    }
}
