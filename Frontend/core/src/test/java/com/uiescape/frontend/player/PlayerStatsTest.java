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

        check(!nextStats.hasBananaWeapon(),
            "Weapon reset in next stage");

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
}
