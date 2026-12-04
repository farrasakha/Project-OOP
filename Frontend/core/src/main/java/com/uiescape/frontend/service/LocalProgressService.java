
package com.uiescape.frontend.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class LocalProgressService
    implements ProgressService {

    private final Preferences preferences;

    public LocalProgressService() {

        preferences = Gdx.app.getPreferences(
            "ui_escape_progress"
        );
    }

    @Override
    public int getHighestCompletedLevel(
        String username
    ) {

        if (username == null) {
            return 0;
        }

        return preferences.getInteger(
            username + ".highestLevel",
            0
        );
    }

    @Override
    public void saveCompletedLevel(
        String username,
        int levelNumber
    ) {

        if (username == null || levelNumber < 1) {
            return;
        }

        int previous =
            getHighestCompletedLevel(username);

        int highest = Math.max(
            previous,
            levelNumber
        );

        preferences.putInteger(
            username + ".highestLevel",
            highest
        );

        preferences.flush();
    }

    @Override
    public boolean hasAchievement(
        String username,
        String achievementId
    ) {

        if (username == null) {
            return false;
        }

        return preferences.getBoolean(
            username + ".achievement."
                + achievementId,
            false
        );
    }

    @Override
    public void saveAchievement(
        String username,
        String achievementId
    ) {

        if (username == null) {
            return;
        }

        preferences.putBoolean(
            username + ".achievement."
                + achievementId,
            true
        );

        preferences.flush();
    }
}
