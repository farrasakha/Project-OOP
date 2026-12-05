package com.uiescape.frontend.player;

import com.uiescape.frontend.projectiles.ProjectileType;

public enum WeaponType {

    NONE(null),
    BANANA(ProjectileType.BANANA),
    ACORN(ProjectileType.ACORN);

    private final ProjectileType projectileType;

    WeaponType(ProjectileType projectileType) {
        this.projectileType = projectileType;
    }

    public ProjectileType getProjectileType() {
        return projectileType;
    }
}
