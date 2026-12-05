package com.uiescape.frontend.service;

import com.uiescape.frontend.level.Level;

public interface ProgressService {

    record Progress(
        int completedStages,
        boolean hiddenTreasure
    ) {

        public boolean canContinue() {

            return canContinue(
                Level.getStageCount()
            );
        }

        public boolean canContinue(
            int totalStages
        ) {

            return completedStages > 0

                && completedStages < totalStages;
        }

        public boolean hasFinishedGame() {

            return completedStages
                >= Level.getStageCount();
        }
    }

    void load(
        String username,
        ServiceCallback<Progress> callback
    );

    void save(
        String username,
        Progress progress,
        ServiceCallback<Progress> callback
    );
}
