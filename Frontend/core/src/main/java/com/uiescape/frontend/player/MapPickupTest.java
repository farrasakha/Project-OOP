package com.uiescape.frontend.player;

public class MapPickupTest {

    private static int passed = 0;

    public static void main(String[] args) {

        PlayerStats stats = new PlayerStats(3);

        int[] events = {0};

        stats.addEventListener((playerStats, event) -> {

            if (event ==
                PlayerStats.Event.MAP_PICKUP_COLLECTED) {

                events[0]++;
            }
        });

        check(
            stats.getCollectedMaps() == 0,
            "Level 3 starts with zero maps"
        );

        check(
            !stats.hasCollectedAllMaps(),
            "Level 3 is initially incomplete"
        );

        check(
            stats.collectMapPickup(),
            "Collect first map"
        );

        check(
            stats.collectMapPickup(),
            "Collect second map"
        );

        check(
            !stats.hasCollectedAllMaps(),
            "Two maps are not enough"
        );

        check(
            stats.collectMapPickup(),
            "Collect third map"
        );

        check(
            stats.getCollectedMaps() == 3,
            "Three maps collected"
        );

        check(
            stats.hasCollectedAllMaps(),
            "All maps collected"
        );

        check(
            !stats.collectMapPickup(),
            "Cannot collect more than three maps"
        );

        check(
            events[0] == 3,
            "Observer receives exactly three map events"
        );

        PlayerStats retry = new PlayerStats(3);

        check(
            retry.getCollectedMaps() == 0,
            "Retry resets map collection"
        );

        retry.takeDamage(3);

        check(
            !retry.collectMapPickup(),
            "Dead player cannot collect maps"
        );

        check(
            !retry.markStageCompleted(),
            "Dead player cannot complete stage"
        );

        System.out.println();

        System.out.println(
            "All map pickup tests passed: " + passed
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
}
