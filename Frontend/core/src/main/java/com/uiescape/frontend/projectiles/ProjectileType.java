package com.uiescape.frontend.projectiles;

public enum ProjectileType {

    BANANA(
        10f,
        10f,

        120f,
        75f,

        85f,
        120f
    ),

    ACORN(
        8f,
        7f,

        145f,
        90f,

        110f,
        150f
    );

    private final float width;
    private final float height;

    private final float playerSpeed;
    private final float enemySpeed;

    private final float playerRange;
    private final float enemyRange;

    ProjectileType(
        float width,
        float height,
        float playerSpeed,
        float enemySpeed,
        float playerRange,
        float enemyRange
    ) {

        this.width = width;
        this.height = height;

        this.playerSpeed = playerSpeed;
        this.enemySpeed = enemySpeed;

        this.playerRange = playerRange;
        this.enemyRange = enemyRange;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public float getSpeed(boolean enemyOwned) {

        return enemyOwned
            ? enemySpeed
            : playerSpeed;
    }

    public float getRange(boolean enemyOwned) {

        return enemyOwned
            ? enemyRange
            : playerRange;
    }
}
