package com.uiescape.frontend.achievement;

import com.uiescape.frontend.service.AuthService;
import com.uiescape.frontend.service.ProgressService;

public class AchievementManager {

    private final AuthService authService;

    private final ProgressService progressService;

    private String notification = "";

    private float notificationTimer;

    public AchievementManager(
        AuthService authService,
        ProgressService progressService
    ) {
        this.authService = authService;
        this.progressService = progressService;
    }

    public void unlock(Achievement achievement) {

        String username = authService.getCurrentUser();

        if (username == null) {
            return;
        }

        if (progressService.hasAchievement(
            username,
            achievement.getId()
        )) {
            return;
        }

        progressService.saveAchievement(
            username,
            achievement.getId()
        );

        notification =
            "Achievement: " + achievement.getTitle();

        notificationTimer = 4f;
    }

    public boolean isUnlocked(Achievement achievement) {

        String username = authService.getCurrentUser();

        if (username == null) {
            return false;
        }

        return progressService.hasAchievement(
            username,
            achievement.getId()
        );
    }

    public void update(float delta) {

        notificationTimer = Math.max(
            0f,
            notificationTimer - delta
        );
    }

    public String getNotification() {

        return notificationTimer > 0f
            ? notification
            : "";
    }

    public void clearNotification() {

        notification = "";

        notificationTimer = 0f;
    }
}
