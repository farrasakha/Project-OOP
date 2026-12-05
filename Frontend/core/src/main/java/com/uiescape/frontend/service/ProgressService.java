package com.uiescape.frontend.service;

public interface ProgressService {

    record Progress(
        int completedStages,
        boolean hiddenTreasure
    ) {

        public boolean canContinue() {
            return canContinue(2);
        }

        public boolean canContinue(int totalStages) {
            return completedStages > 0
                && completedStages < totalStages;
        }

        public boolean hasFinishedGame() {
            return completedStages >= 2;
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
