
package com.uiescape.frontend.level;

import com.uiescape.frontend.player.PlayerStats;
import com.uiescape.frontend.player.WeaponType;

import java.util.ArrayList;
import java.util.List;

public class InventoryAdapterTest {

    private static int passed = 0;

    public static void main(String[] args) {

        testCoinAndKeyAdapter();

        testHealthAdapter();

        testWeaponAdapter();

        testMapAdapter();

        testCollectibleAdapter();

        testChestEventAdapter();

        System.out.println(
            "\nAll inventory adapter tests passed: "
                + passed
        );
    }

    private static void check(
        boolean condition,
        String message
    ) {

        if (!condition) {

            throw new AssertionError(
                "FAIL: " + message
            );
        }

        passed++;

        System.out.println(
            "PASS: " + message
        );
    }

    // =========================
    // COIN AND KEY
    // =========================

    private static void testCoinAndKeyAdapter() {

        PlayerStats stats =
            new PlayerStats(3);

        InteractionMediator.Inventory adapter =
            new InventoryAdapter(stats);

        check(
            adapter.getCoins() == 0,
            "Adapter initially has zero coins"
        );

        adapter.addCoin();

        check(
            stats.getCoins() == 1,
            "Adapter forwards coin collection"
        );

        check(
            adapter.getCoins() == 1,
            "Adapter returns current coin count"
        );

        adapter.addKey();

        check(
            stats.getKeys() == 1,
            "Adapter forwards key collection"
        );

        check(
            adapter.useKey(),
            "Adapter uses available key"
        );

        check(
            stats.getKeys() == 0,
            "Used key is removed from player stats"
        );

        check(
            !adapter.useKey(),
            "Adapter rejects unavailable key"
        );
    }

    // =========================
    // HEALTH
    // =========================

    private static void testHealthAdapter() {

        PlayerStats stats =
            new PlayerStats(3);

        InteractionMediator.Inventory adapter =
            new InventoryAdapter(stats);

        check(
            !adapter.addLife(),
            "Adapter rejects healing at full health"
        );

        stats.takeDamage(1);

        check(
            adapter.addLife(),
            "Adapter restores missing life"
        );

        check(
            stats.getLives() == 3,
            "Player health is restored through adapter"
        );

        stats.update(2f);

        stats.takeDamage(3);

        check(
            !adapter.addLife(),
            "Adapter cannot heal dead player"
        );
    }

    // =========================
    // WEAPONS
    // =========================

    private static void testWeaponAdapter() {

        PlayerStats stats =
            new PlayerStats(3);

        InteractionMediator.Inventory adapter =
            new InventoryAdapter(stats);

        adapter.unlockBananaWeapon();

        check(
            stats.hasBananaWeapon(),
            "Adapter unlocks banana weapon"
        );

        check(
            stats.getActiveWeapon()
                == WeaponType.BANANA,
            "Banana becomes active through adapter"
        );

        adapter.unlockNutWeapon();

        check(
            stats.hasNutWeapon(),
            "Adapter unlocks acorn weapon"
        );

        check(
            stats.getActiveWeapon()
                == WeaponType.BANANA,
            "Acorn collection preserves active banana"
        );
    }

    // =========================
    // MAP EXCHANGE
    // =========================

    private static void testMapAdapter() {

        PlayerStats stats =
            new PlayerStats(3);

        InteractionMediator.Inventory adapter =
            new InventoryAdapter(stats);

        check(
            !adapter.hasMap(),
            "Adapter initially reports no map"
        );

        check(
            !adapter.exchangeMap(2),
            "Adapter rejects insufficient coins"
        );

        adapter.addCoin();

        adapter.addCoin();

        adapter.addCoin();

        check(
            adapter.exchangeMap(2),
            "Adapter exchanges coins for map"
        );

        check(
            adapter.hasMap(),
            "Adapter reports acquired map"
        );

        check(
            adapter.getCoins() == 1,
            "Adapter reports remaining coins"
        );

        check(
            !adapter.exchangeMap(1),
            "Adapter rejects duplicate map exchange"
        );
    }

    // =========================
    // COLLECTIBLE
    // =========================

    private static void testCollectibleAdapter() {

        PlayerStats stats =
            new PlayerStats(3);

        InteractionMediator.Inventory adapter =
            new InventoryAdapter(stats);

        List<PlayerStats.Event> events =
            new ArrayList<>();

        stats.addEventListener(
            (changedStats, event) ->
                events.add(event)
        );

        adapter.unlockSecretCollectible();

        check(
            stats.hasSecretCollectible(),
            "Adapter unlocks secret collectible"
        );

        check(
            events.equals(
                List.of(
                    PlayerStats.Event
                        .SECRET_COLLECTIBLE_ACQUIRED
                )
            ),
            "Adapter forwards collectible event"
        );

        adapter.unlockSecretCollectible();

        check(
            events.size() == 1,
            "Duplicate collectible emits no additional event"
        );
    }

    // =========================
    // CHEST EVENT
    // =========================

    private static void testChestEventAdapter() {

        PlayerStats stats =
            new PlayerStats(3);

        InteractionMediator.Inventory adapter =
            new InventoryAdapter(stats);

        List<PlayerStats.Event> events =
            new ArrayList<>();

        stats.addEventListener(
            (changedStats, event) ->
                events.add(event)
        );

        adapter.addKey();

        events.clear();

        check(
            adapter.useKey(),
            "Chest interaction consumes available key"
        );

        adapter.chestOpened();

        check(
            events.equals(
                List.of(
                    PlayerStats.Event.KEY_USED,
                    PlayerStats.Event.CHEST_OPENED
                )
            ),
            "Chest interaction emits events in correct order"
        );

        check(
            stats.getKeys() == 0,
            "Chest interaction leaves correct key count"
        );
    }
}
