
package com.uiescape.frontend.audio;

import com.uiescape.frontend.input.Command;
import com.uiescape.frontend.input.PauseCommand;

import com.uiescape.frontend.player.PlayerStats;
import com.uiescape.frontend.state.GameManager;

public class AudioManagerTest {

    private static int passed = 0;

    public static void main(String[] args) {

        testEventMapping();

        testVolumeControl();

        testObserverLifecycle();

        testMissingAudio();

        testPauseIntegration();

        System.out.println(
            "\nAll audio manager tests passed: "
                + passed
        );
    }

    private static void check(
        boolean condition,
        String message
    ) {

        if (!condition) {

            throw new AssertionError(
                "FAIL: " + message
            );
        }

        passed++;

        System.out.println(
            "PASS: " + message
        );
    }

    // =========================
    // EVENT MAPPING
    // =========================

    private static void testEventMapping() {

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.COIN_COLLECTED
            ) == AudioManager.Sfx.COIN,
            "Coin event maps to coin sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.KEY_COLLECTED
            ) == AudioManager.Sfx.KEY,
            "Key event maps to key sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.KEY_USED
            ) == null,
            "Key usage does not duplicate chest sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.CHEST_OPENED
            ) == AudioManager.Sfx.CHEST,
            "Chest event maps to chest sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.HEART_COLLECTED
            ) == AudioManager.Sfx.HEART,
            "Heart event maps to heart sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.DAMAGE_TAKEN
            ) == AudioManager.Sfx.DAMAGE,
            "Damage event maps to damage sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.GAME_OVER
            ) == AudioManager.Sfx.GAME_OVER,
            "Game over event maps to game over sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.BANANA_UNLOCKED
            ) == AudioManager.Sfx.WEAPON_UNLOCK,
            "Banana event maps to weapon unlock sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.ACORN_UNLOCKED
            ) == AudioManager.Sfx.WEAPON_UNLOCK,
            "Acorn event maps to weapon unlock sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.WEAPON_SWITCHED
            ) == AudioManager.Sfx.WEAPON_SWITCH,
            "Weapon switch maps to switch sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.MAP_ACQUIRED
            ) == AudioManager.Sfx.MAP,
            "Map event maps to map sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event
                    .SECRET_COLLECTIBLE_ACQUIRED
            ) == AudioManager.Sfx.ACHIEVEMENT,
            "Collectible event maps to achievement sound"
        );

        check(
            AudioManager.soundForEvent(
                PlayerStats.Event.STAGE_COMPLETED
            ) == AudioManager.Sfx.STAGE_COMPLETE,
            "Stage completion maps to completion sound"
        );

        check(
            AudioManager.soundForEvent(null) == null,
            "Null gameplay event is handled safely"
        );
    }

    // =========================
    // VOLUME CONTROL
    // =========================

    private static void testVolumeControl() {

        AudioManager audio =
            new AudioManager();

        check(
            audio.getMusicVolume() == 0.5f,
            "Default music volume is correct"
        );

        check(
            audio.getSoundVolume() == 0.7f,
            "Default sound volume is correct"
        );

        audio.setMusicVolume(2f);

        check(
            audio.getMusicVolume() == 1f,
            "Music volume is capped at one"
        );

        audio.setMusicVolume(-1f);

        check(
            audio.getMusicVolume() == 0f,
            "Music volume cannot be negative"
        );

        audio.setSoundVolume(2f);

        check(
            audio.getSoundVolume() == 1f,
            "Sound volume is capped at one"
        );

        audio.setSoundVolume(-1f);

        check(
            audio.getSoundVolume() == 0f,
            "Sound volume cannot be negative"
        );

        audio.setSoundVolume(Float.NaN);

        check(
            audio.getSoundVolume() == 0f,
            "Invalid volume is handled safely"
        );

        audio.dispose();
    }

    // =========================
    // OBSERVER LIFECYCLE
    // =========================

    private static void testObserverLifecycle() {

        AudioManager audio =
            new AudioManager();

        PlayerStats firstStats =
            new PlayerStats(3);

        PlayerStats secondStats =
            new PlayerStats(3);

        check(
            !audio.isAttachedTo(firstStats),
            "Audio initially has no player observer"
        );

        audio.attach(firstStats);

        check(
            audio.isAttachedTo(firstStats),
            "Audio attaches to current player stats"
        );

        audio.attach(firstStats);

        check(
            audio.isAttachedTo(firstStats),
            "Repeated attachment remains valid"
        );

        firstStats.addCoin();

        check(
            firstStats.getCoins() == 1,
            "Gameplay event works without audio assets"
        );

        audio.attach(secondStats);

        check(
            !audio.isAttachedTo(firstStats),
            "Previous stage is detached"
        );

        check(
            audio.isAttachedTo(secondStats),
            "Audio attaches to new stage"
        );

        audio.detach();

        check(
            !audio.isAttachedTo(secondStats),
            "Audio observer can be detached"
        );

        audio.attach(firstStats);

        audio.dispose();

        check(
            !audio.isAttachedTo(firstStats),
            "Disposal detaches player observer"
        );

        audio.attach(secondStats);

        check(
            !audio.isAttachedTo(secondStats),
            "Disposed audio cannot attach new observer"
        );
    }

    // =========================
    // MISSING AUDIO ASSETS
    // =========================

    private static void testMissingAudio() {

        AudioManager audio =
            new AudioManager();

        check(
            audio.getLoadedMusicCount() == 0,
            "Missing music resources are handled safely"
        );

        check(
            audio.getLoadedSoundCount() == 0,
            "Missing sound resources are handled safely"
        );

        audio.playMenuMusic();

        audio.playGameplayMusic();

        audio.playShootSound();

        audio.playSound(
            AudioManager.Sfx.COIN
        );

        check(
            !audio.isDisposed(),
            "Missing audio playback does not crash"
        );

        audio.pauseMusic();

        check(
            audio.isMusicPaused(),
            "Music pause flag is stored"
        );

        audio.resumeMusic();

        check(
            !audio.isMusicPaused(),
            "Music resume clears pause flag"
        );

        audio.pauseMusic();

        audio.stopMusic();

        check(
            !audio.isMusicPaused(),
            "Stopping music clears pause state"
        );

        audio.dispose();

        check(
            audio.isDisposed(),
            "Audio resources can be disposed"
        );

        audio.dispose();

        check(
            audio.isDisposed(),
            "Repeated disposal is safe"
        );
    }

    // =========================
    // PAUSE INTEGRATION
    // =========================

    private static void testPauseIntegration() {

        GameManager manager =
            new GameManager();

        Command pause =
            new PauseCommand(
                manager::togglePause
            );

        check(
            manager.getState()
                == GameManager.State.MAIN_MENU,
            "Game starts in main menu"
        );

        pause.execute(0f);

        check(
            manager.getState()
                == GameManager.State.MAIN_MENU,
            "Pause command cannot pause main menu"
        );

        manager.startPlaying();

        check(
            manager.isPlaying(),
            "Game enters playing state"
        );

        pause.execute(0f);

        check(
            manager.isPaused(),
            "Pause command changes game to paused"
        );

        check(
            !manager.isPlaying(),
            "Paused game disables gameplay update"
        );

        pause.execute(0f);

        check(
            manager.isPlaying(),
            "Pause command resumes gameplay"
        );

        manager.completeLevel();

        pause.execute(0f);

        check(
            manager.getState()
                == GameManager.State.LEVEL_COMPLETE,
            "Completed level cannot be paused"
        );

        manager.startPlaying();

        PlayerStats stats =
            new PlayerStats(3);

        stats.addListener(
            manager::onStatsChanged
        );

        stats.takeDamage(3);

        check(
            manager.getState()
                == GameManager.State.GAME_OVER,
            "Lethal damage enters game over state"
        );

        pause.execute(0f);

        check(
            manager.getState()
                == GameManager.State.GAME_OVER,
            "Game over cannot resume through pause"
        );

        manager.showVictory();

        pause.execute(0f);

        check(
            manager.getState()
                == GameManager.State.VICTORY,
            "Victory state cannot be paused"
        );
    }
}
