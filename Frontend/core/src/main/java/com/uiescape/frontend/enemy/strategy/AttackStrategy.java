package com.uiescape.frontend.enemy.strategy;

import com.uiescape.frontend.enemy.Enemy;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.projectiles.ProjectileSystem;

public interface AttackStrategy {

    void attack(
        Enemy enemy,
        Player player,
        PlayerStats stats,
        ProjectileSystem projectiles,
        float delta
    );

    default void reset() {
    }

    default boolean isPreparing() {
        return false;
    }
}
