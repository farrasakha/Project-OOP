package com.uiescape.frontend.input;

import com.uiescape.frontend.player.PlayerStats;

public class SwitchWeaponCommand implements Command {

    private final PlayerStats stats;

    public SwitchWeaponCommand(PlayerStats stats) {

        this.stats = stats;
    }

    @Override
    public void execute(float delta) {

        stats.switchWeapon();
    }
}
