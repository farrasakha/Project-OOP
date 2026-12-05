package com.uiescape.frontend.player;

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


}
