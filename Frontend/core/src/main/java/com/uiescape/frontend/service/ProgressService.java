
package com.uiescape.frontend.service;

public interface ProgressService {

    int getHighestCompletedLevel(
        String username
    );

    void saveCompletedLevel(
        String username,
        int levelNumber
    );

    boolean hasAchievement(
        String username,
        String achievementId
    );

    void saveAchievement(
        String username,
        String achievementId
    );
}
