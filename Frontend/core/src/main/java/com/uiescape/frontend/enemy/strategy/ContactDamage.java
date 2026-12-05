package com.uiescape.frontend.enemy.strategy;

import com.uiescape.frontend.enemy.Enemy;

import com.uiescape.frontend.player.Player;
import com.uiescape.frontend.player.PlayerStats;

import com.uiescape.frontend.projectiles.ProjectileSystem;

public class ContactDamage implements AttackStrategy {

    private final int damage;

    public ContactDamage(int damage) {

        this.damage = damage;
    }

    @Override
    public void attack(
        Enemy enemy,
        Player player,
        PlayerStats stats,
        ProjectileSystem projectiles,
        float delta
    ) {

        if (stats.isDead()) {
            return;
        }

        if (enemy.getBounds().overlaps(
            player.getBounds()
        )) {

            stats.takeDamage(damage);
        }
    }
}
