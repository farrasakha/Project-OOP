package com.uiescape.frontend.player;

import java.util.ArrayList;
import java.util.List;

public class PlayerStatsTest {

    private static int passed = 0;

    public static void main(String[] args) {

        testInitialStats();
        testCoin();
        testKey();
        testDamage();
        testInvulnerability();
        testAddLife();
        testWeapon();
        testMapExchange();
        testDeath();
        testNextStage();
        testDeadPlayerCannotAdvance();
        testNutWeapon();
        testSecretCollectible();
        testAdditionalInventoryReset();
        testObserverNotification();
        testActiveWeapon();
        testWeaponSwitching();
        testWeaponSwitchObserver();
        testActiveWeaponStageTransition();
        testInventoryEvents();
        testHealthEvents();
        testWeaponEvents();
        testMapAndCollectibleEvents();
        testStageCompletionEvents();
        testEventListenerLifecycle();

        System.out.println(
            "\nAll tests passed: " + passed
        );
    }

    private static void check(
        boolean condition,
        String message
    ) {
        if (!condition) {
            throw new AssertionError(
                "FAILED: " + message
            );
        }

        passed++;
        System.out.println("PASS: " + message);
    }

    private static void testInitialStats() {

        PlayerStats stats = new PlayerStats(3);

        check(stats.getLives() == 3,
            "Initial lives");

        check(stats.getCoins() == 0,
            "Initial coins");

        check(stats.getKeys() == 0,
            "Initial keys");
    }

    private static void testCoin() {

        PlayerStats stats = new PlayerStats(3);

        stats.addCoin();
        stats.addCoin();

        check(stats.getCoins() == 2,
            "Collect coins");
    }

    private static void testKey() {

        PlayerStats stats = new PlayerStats(3);

        check(!stats.useKey(),
            "Cannot use unavailable key");

        stats.addKey();

        check(stats.hasKey(),
            "Collect key");

        check(stats.useKey(),
            "Use key");

        check(stats.getKeys() == 0,
            "Key removed after use");
    }

    private static void testDamage() {

        PlayerStats stats = new PlayerStats(3);

        stats.takeDamage(1);

        check(stats.getLives() == 2,
            "Receive damage");

        check(stats.isInvulnerable(),
            "Activate invulnerability");
    }

    private static void testInvulnerability() {

        PlayerStats stats = new PlayerStats(3);

        stats.takeDamage(1);

        check(!stats.takeDamage(1),
            "Block repeated damage");

        stats.update(1.5f);

        check(!stats.isInvulnerable(),
            "Invulnerability expires");

        check(stats.takeDamage(1),
            "Receive damage again");

        check(stats.getLives() == 1,
            "Correct remaining lives");
    }

    private static void testAddLife() {

        PlayerStats stats = new PlayerStats(2);

        check(stats.addLife(),
            "Restore life");

        check(stats.getLives() == 3,
            "Lives restored");

        check(!stats.addLife(),
            "Cannot exceed maximum lives");
    }

    private static void testWeapon() {

        PlayerStats stats = new PlayerStats(3);

        check(!stats.canAttack(),
            "Cannot attack without weapon");

        stats.unlockBananaWeapon();

        check(stats.hasBananaWeapon(),
            "Unlock banana weapon");

        check(stats.canAttack(),
            "Can attack with weapon");
    }

    private static void testMapExchange() {

        PlayerStats stats = new PlayerStats(3);

        check(!stats.exchangeMap(2),
            "Reject insufficient coins");

        stats.addCoin();
        stats.addCoin();
        stats.addCoin();

        check(stats.exchangeMap(2),
            "Exchange coins for map");

        check(stats.hasMap(),
            "Map obtained");

        check(stats.getCoins() == 1,
            "Correct remaining coins");

        check(!stats.exchangeMap(1),
            "Cannot exchange map twice");
    }

    private static void testDeath() {

        PlayerStats stats = new PlayerStats(3);

        stats.unlockBananaWeapon();
        stats.takeDamage(3);

        check(stats.isDead(),
            "Detect player death");

        check(!stats.canAttack(),
            "Dead player cannot attack");

        check(!stats.addLife(),
            "Dead player cannot restore life");
    }

    private static void testNextStage() {
        PlayerStats currentStats = new PlayerStats(3);
        currentStats.takeDamage(1);

        currentStats.addCoin();
        currentStats.addCoin();
        currentStats.addCoin();

        currentStats.addKey();
        currentStats.unlockBananaWeapon();
        currentStats.exchangeMap(1);

        PlayerStats nextStats = currentStats.createNextStageStats();

        check(nextStats != currentStats,
            "Next stage uses a new PlayerStats object");

        check(nextStats.getLives() == 2,
            "Lives preserved between stages");

        check(nextStats.getCoins() == 0,
            "Coins reset in next stage");

        check(nextStats.getKeys() == 0,
            "Keys reset in next stage");

        check(nextStats.hasBananaWeapon(),
            "Banana preserved in next stage");

        check(!nextStats.hasMap(),
            "Map reset in next stage");

        check(!nextStats.isInvulnerable(),
            "Invulnerability reset in next stage");

        check(currentStats.getCoins() == 2
                && currentStats.hasBananaWeapon(),
            "Previous stage stats remain unchanged");
    }

    private static void testDeadPlayerCannotAdvance() {
        PlayerStats stats = new PlayerStats(3);
        stats.takeDamage(3);
        boolean rejected = false;

        try {
            stats.createNextStageStats();
        } catch (IllegalStateException exception) {
            rejected = true;
        }

        check(rejected, "Dead player cannot advance to next stage");
    }

    private static void testNutWeapon() {
        PlayerStats stats = new PlayerStats(3);

        check(!stats.hasNutWeapon(), "Initially no nut weapon");
        check(!stats.canAttackWithNut(), "Cannot attack without nut");

        stats.unlockNutWeapon();

        check(stats.hasNutWeapon(), "Nut weapon unlocked");
        check(stats.canAttackWithNut(), "Can attack with nut");
        check(!stats.canAttack(), "Nut does not unlock banana attack");

        stats.unlockBananaWeapon();

        check(stats.canAttack() && stats.canAttackWithNut(),
            "Both weapons can be used");

        stats.takeDamage(3);

        check(!stats.canAttackWithNut(), "Dead player cannot attack with nut");
    }

    private static void testSecretCollectible() {
        PlayerStats stats = new PlayerStats(3);
        check(!stats.hasSecretCollectible(), "Initially no secret collectible");

        stats.unlockSecretCollectible();

        check(stats.hasSecretCollectible(), "Secret collectible unlocked");
    }

    private static void testAdditionalInventoryReset() {
        PlayerStats stats = new PlayerStats(3);

        stats.unlockBananaWeapon();
        stats.unlockNutWeapon();
        stats.unlockSecretCollectible();

        PlayerStats nextStats = stats.createNextStageStats();

        check(nextStats.hasBananaWeapon(),
            "Banana carried to next stage");
        check(!nextStats.hasNutWeapon(),
            "Nut reset in next stage");
        check(!nextStats.hasSecretCollectible(),
            "Secret collectible reset in next stage");
        check(stats.hasNutWeapon()
                && stats.hasSecretCollectible(),
            "Previous inventory remains unchanged");
    }

    private static void testObserverNotification() {
        PlayerStats stats = new PlayerStats(3);
        int[] notifications = {0};
        PlayerStats.Listener listener =
            changedStats -> notifications[0]++;

        stats.addListener(listener);
        check(notifications[0] == 1,
            "Observer receives initial stats");

        stats.unlockNutWeapon();
        check(notifications[0] == 2,
            "Nut unlock notifies observer");

        stats.unlockNutWeapon();
        check(notifications[0] == 2,
            "Duplicate nut does not notify observer");

        stats.unlockSecretCollectible();
        check(notifications[0] == 3,
            "Collectible notifies observer");

        stats.removeListener(listener);
        stats.addCoin();
        check(notifications[0] == 3,
            "Removed observer receives no notification");
    }

    private static void testActiveWeapon() {
        PlayerStats stats = new PlayerStats(3);

        check(
            stats.getActiveWeapon() == WeaponType.NONE,
            "Initially no active weapon"
        );

        check(
            !stats.canAttackWithActiveWeapon(),
            "Cannot attack without active weapon"
        );

        check(
            !stats.switchWeapon(),
            "Cannot switch without weapons"
        );

        stats.unlockBananaWeapon();

        check(
            stats.getActiveWeapon() == WeaponType.BANANA,
            "Banana becomes active when unlocked"
        );

        check(
            stats.canAttackWithActiveWeapon(),
            "Can attack with active banana"
        );

        check(
            !stats.switchWeapon(),
            "Cannot switch before acquiring acorn"
        );

        stats.unlockNutWeapon();

        check(
            stats.getActiveWeapon() == WeaponType.BANANA,
            "Acorn unlock preserves active banana"
        );

        PlayerStats nutOnly = new PlayerStats(3);

        nutOnly.unlockNutWeapon();

        check(
            nutOnly.getActiveWeapon() == WeaponType.ACORN,
            "Acorn becomes active if obtained first"
        );

        check(
            nutOnly.hasAcornWeapon(),
            "Acorn ownership alias works"
        );
    }

    private static void testWeaponSwitching() {

        PlayerStats stats = new PlayerStats(3);

        stats.unlockBananaWeapon();
        stats.unlockNutWeapon();

        check(
            stats.switchWeapon(),
            "Switch to acorn succeeds"
        );

        check(
            stats.getActiveWeapon() == WeaponType.ACORN,
            "Acorn is now active"
        );

        check(
            stats.canAttackWithActiveWeapon(),
            "Can attack with active acorn"
        );

        check(
            stats.switchWeapon(),
            "Switch back to banana succeeds"
        );

        check(
            stats.getActiveWeapon() == WeaponType.BANANA,
            "Banana is active again"
        );

        stats.takeDamage(3);

        check(
            !stats.switchWeapon(),
            "Dead player cannot switch weapons"
        );

        check(
            !stats.canAttackWithActiveWeapon(),
            "Dead player cannot attack with active weapon"
        );
    }

    private static void testWeaponSwitchObserver() {

        PlayerStats stats = new PlayerStats(3);

        int[] notifications = {0};

        PlayerStats.Listener listener =
            changedStats -> notifications[0]++;

        stats.addListener(listener);

        stats.unlockBananaWeapon();

        int previousNotifications = notifications[0];

        stats.switchWeapon();

        check(
            notifications[0] == previousNotifications,
            "Rejected switch does not notify observer"
        );

        stats.unlockNutWeapon();

        previousNotifications = notifications[0];

        stats.switchWeapon();

        check(
            notifications[0] == previousNotifications + 1,
            "Successful switch notifies observer"
        );

        stats.unlockNutWeapon();

        check(
            stats.getActiveWeapon() == WeaponType.ACORN,
            "Duplicate unlock does not change active weapon"
        );

        stats.removeListener(listener);
    }

    private static void testActiveWeaponStageTransition() {

        PlayerStats stats = new PlayerStats(3);

        stats.unlockBananaWeapon();
        stats.unlockNutWeapon();

        stats.switchWeapon();

        PlayerStats nextStats = stats.createNextStageStats();

        check(
            nextStats.hasBananaWeapon(),
            "Next stage preserves banana ownership"
        );

        check(
            nextStats.getActiveWeapon() == WeaponType.BANANA,
            "Next stage starts with active banana"
        );

        check(
            !nextStats.hasNutWeapon(),
            "Next stage resets acorn ownership"
        );

        check(
            stats.getActiveWeapon() == WeaponType.ACORN,
            "Previous stage active weapon remains unchanged"
        );
    }


    private static void testInventoryEvents() {

        PlayerStats stats = new PlayerStats(3);

        List<PlayerStats.Event> events =
            new ArrayList<>();

        stats.addEventListener(
            (changedStats, event) -> events.add(event)
        );

        check(
            events.isEmpty(),
            "Event registration does not emit gameplay event"
        );

        stats.addCoin();

        check(
            events.equals(
                List.of(PlayerStats.Event.COIN_COLLECTED)
            ),
            "Coin collection emits correct event"
        );

        events.clear();

        stats.addKey();

        check(
            events.equals(
                List.of(PlayerStats.Event.KEY_COLLECTED)
            ),
            "Key collection emits correct event"
        );

        events.clear();

        check(
            stats.useKey(),
            "Available key can be used"
        );

        check(
            events.equals(
                List.of(PlayerStats.Event.KEY_USED)
            ),
            "Key usage emits correct event"
        );

        events.clear();

        check(
            !stats.useKey(),
            "Unavailable key is rejected"
        );

        check(
            events.isEmpty(),
            "Rejected key usage emits no event"
        );

        stats.notifyChestOpened();

        check(
            events.equals(
                List.of(PlayerStats.Event.CHEST_OPENED)
            ),
            "Chest notification emits correct event"
        );
    }

    private static void testHealthEvents() {

        PlayerStats stats = new PlayerStats(3);

        List<PlayerStats.Event> events =
            new ArrayList<>();

        stats.addEventListener(
            (changedStats, event) -> events.add(event)
        );

        check(
            !stats.addLife() && events.isEmpty(),
            "Full health emits no heart event"
        );

        stats.takeDamage(1);

        check(
            events.equals(
                List.of(PlayerStats.Event.DAMAGE_TAKEN)
            ),
            "Damage emits correct event"
        );

        events.clear();

        check(
            !stats.takeDamage(1)
                && events.isEmpty(),
            "Invulnerability blocks damage event"
        );

        stats.addLife();

        check(
            events.equals(
                List.of(PlayerStats.Event.HEART_COLLECTED)
            ),
            "Successful healing emits heart event"
        );

        events.clear();

        stats.update(
            PlayerStats.INVULNERABILITY + 0.1f
        );

        check(
            events.isEmpty(),
            "Immunity expiration emits no gameplay event"
        );

        stats.takeDamage(3);

        check(
            events.equals(
                List.of(
                    PlayerStats.Event.DAMAGE_TAKEN,
                    PlayerStats.Event.GAME_OVER
                )
            ),
            "Lethal damage emits damage then game over"
        );

        events.clear();

        check(
            !stats.takeDamage(1)
                && events.isEmpty(),
            "Dead player emits no duplicate game over"
        );
    }

    private static void testWeaponEvents() {

        PlayerStats stats = new PlayerStats(3);

        List<PlayerStats.Event> events =
            new ArrayList<>();

        stats.addEventListener(
            (changedStats, event) -> events.add(event)
        );

        stats.unlockBananaWeapon();

        check(
            events.equals(
                List.of(PlayerStats.Event.BANANA_UNLOCKED)
            ),
            "Banana unlock emits correct event"
        );

        events.clear();

        stats.unlockBananaWeapon();

        check(
            events.isEmpty(),
            "Duplicate banana emits no event"
        );

        stats.switchWeapon();

        check(
            events.isEmpty(),
            "Rejected weapon switch emits no event"
        );

        stats.unlockNutWeapon();

        check(
            events.equals(
                List.of(PlayerStats.Event.ACORN_UNLOCKED)
            ),
            "Acorn unlock emits correct event"
        );

        events.clear();

        stats.unlockNutWeapon();

        check(
            events.isEmpty(),
            "Duplicate acorn emits no event"
        );

        stats.switchWeapon();

        check(
            events.equals(
                List.of(PlayerStats.Event.WEAPON_SWITCHED)
            ),
            "Weapon switching emits correct event"
        );

        check(
            stats.getActiveWeapon() == WeaponType.ACORN,
            "Weapon event preserves selected weapon"
        );
    }

    private static void testMapAndCollectibleEvents() {

        PlayerStats stats = new PlayerStats(3);

        List<PlayerStats.Event> events =
            new ArrayList<>();

        stats.addEventListener(
            (changedStats, event) -> events.add(event)
        );

        check(
            !stats.exchangeMap(2)
                && events.isEmpty(),
            "Failed map exchange emits no event"
        );

        stats.addCoin();
        stats.addCoin();

        events.clear();

        stats.exchangeMap(2);

        check(
            events.equals(
                List.of(PlayerStats.Event.MAP_ACQUIRED)
            ),
            "Successful map exchange emits correct event"
        );

        events.clear();

        stats.exchangeMap(2);

        check(
            events.isEmpty(),
            "Duplicate map exchange emits no event"
        );

        stats.unlockSecretCollectible();

        check(
            events.equals(
                List.of(
                    PlayerStats.Event.SECRET_COLLECTIBLE_ACQUIRED
                )
            ),
            "Secret collectible emits correct event"
        );

        events.clear();

        stats.unlockSecretCollectible();

        check(
            events.isEmpty(),
            "Duplicate collectible emits no event"
        );
    }

    private static void testStageCompletionEvents() {

        PlayerStats stats = new PlayerStats(3);

        List<PlayerStats.Event> events =
            new ArrayList<>();

        stats.addEventListener(
            (changedStats, event) -> events.add(event)
        );

        check(
            !stats.isStageCompleted(),
            "New stage is initially incomplete"
        );

        check(
            stats.markStageCompleted(),
            "Stage can be marked completed"
        );

        check(
            stats.isStageCompleted(),
            "Stage completion flag is stored"
        );

        check(
            events.equals(
                List.of(PlayerStats.Event.STAGE_COMPLETED)
            ),
            "Stage completion emits correct event"
        );

        check(
            !stats.markStageCompleted(),
            "Duplicate stage completion is rejected"
        );

        check(
            events.size() == 1,
            "Stage completed event is emitted only once"
        );

        PlayerStats nextStats =
            stats.createNextStageStats();

        check(
            !nextStats.isStageCompleted(),
            "Next stage resets completion flag"
        );

        PlayerStats deadStats =
            new PlayerStats(3);

        deadStats.takeDamage(3);

        check(
            !deadStats.markStageCompleted(),
            "Dead player cannot complete stage"
        );
    }

    private static void testEventListenerLifecycle() {

        PlayerStats stats = new PlayerStats(3);

        int[] generalNotifications = {0};

        List<PlayerStats.Event> events =
            new ArrayList<>();

        PlayerStats.Listener generalListener =
            changedStats -> generalNotifications[0]++;

        PlayerStats.EventListener eventListener =
            (changedStats, event) -> events.add(event);

        stats.addListener(generalListener);

        stats.addEventListener(eventListener);
        stats.addEventListener(eventListener);

        stats.addEventListener(null);

        stats.addCoin();

        check(
            events.size() == 1,
            "Duplicate event registration is ignored"
        );

        check(
            generalNotifications[0] == 2,
            "General observer remains functional"
        );

        int previousNotifications =
            generalNotifications[0];

        stats.notifyChestOpened();

        check(
            generalNotifications[0]
                == previousNotifications,
            "Chest event does not notify general observer"
        );

        check(
            events.get(events.size() - 1)
                == PlayerStats.Event.CHEST_OPENED,
            "Chest event reaches detailed observer"
        );

        int previousEvents = events.size();

        stats.removeEventListener(eventListener);

        stats.addCoin();

        check(
            events.size() == previousEvents,
            "Removed event observer receives no event"
        );

        check(
            generalNotifications[0]
                == previousNotifications + 1,
            "General observer survives event listener removal"
        );

        stats.removeListener(generalListener);
    }

}
