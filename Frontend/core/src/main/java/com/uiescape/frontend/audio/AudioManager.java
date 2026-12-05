package com.uiescape.frontend.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;

import com.uiescape.frontend.player.PlayerStats;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AudioManager implements PlayerStats.EventListener {

    private static final String TAG = "AudioManager";

    private static final String AUDIO_PATH = "audio/";

    // =========================
    // AUDIO RESOURCES
    // =========================

    private final Map<String, Sound> sounds =
        new HashMap<>();

    private final Set<String> unavailableSounds =
        new HashSet<>();

    private Music currentMusic;

    private boolean musicPaused;

    private float musicVolume = 0.35f;

    private float soundVolume = 0.70f;

    // =========================
    // BACKGROUND MUSIC
    // =========================

    public void playMusic(String name) {

        if (name == null || name.isBlank()) {
            return;
        }

        // All screens and levels use bgm.mp3.
        // Do not reload music during state transitions.

        if (currentMusic != null) {

            if (!musicPaused && !currentMusic.isPlaying()) {
                currentMusic.play();
            }

            return;
        }

        String path = AUDIO_PATH + "bgm.mp3";

        FileHandle file = Gdx.files.internal(path);

        if (!file.exists()) {

            Gdx.app.log(
                TAG,
                "Missing BGM: " + path
            );

            return;
        }

        try {

            currentMusic = Gdx.audio.newMusic(file);

            currentMusic.setLooping(true);

            currentMusic.setVolume(musicVolume);

            if (!musicPaused) {

                currentMusic.play();
            }

        } catch (RuntimeException exception) {

            Gdx.app.error(
                TAG,
                "Failed to load BGM: " + path,
                exception
            );

            stopMusic();
        }
    }

    // =========================
    // PAUSE AND RESUME MUSIC
    // =========================

    public void setMusicPaused(boolean paused) {

        musicPaused = paused;

        if (currentMusic == null) {
            return;
        }

        if (paused) {

            currentMusic.pause();

        } else if (!currentMusic.isPlaying()) {

            currentMusic.play();
        }
    }

    public boolean isMusicPaused() {

        return musicPaused;
    }

    public void stopMusic() {

        if (currentMusic != null) {

            currentMusic.stop();

            currentMusic.dispose();

            currentMusic = null;
        }
    }

    // =========================
    // SOUND FILE MAPPING
    // =========================

    private String resolveSoundFile(String name) {

        if (name == null) {
            return null;
        }

        return switch (name) {

            case "coin", "coin_pickup" ->
                "coin_pickup.mp3";

            case "key", "key_pickup" ->
                "key_pickup.mp3";

            case "chest", "chest_open" ->
                "chest_open.mp3";

            case "chest_lock", "locked" ->
                "chest_lock.mp3";

            case "heal", "heart_pickup" ->
                "heart_pickup.mp3";

            case "banana", "acorn", "weapon_throw" ->
                "weapon_throw.mp3";

            case "weapon_unlock" ->
                "weapon_unlock.mp3";

            case "achievement", "collection_pick" ->
                "collection_pick.mp3";

            case "level_complete", "level_passed" ->
                "level_passed.mp3";

            case "game_over" ->
                "game_over.mp3";

            // No separate assets available yet.

            case "click", "hurt", "stun",
                 "switch_weapon", "exchange",
                 "victory" -> null;

            default -> null;
        };
    }

    // =========================
    // LOAD SOUND EFFECTS
    // =========================

    private Sound loadSound(String filename) {

        if (filename == null) {
            return null;
        }

        if (unavailableSounds.contains(filename)) {
            return null;
        }

        Sound cached = sounds.get(filename);

        if (cached != null) {

            return cached;
        }

        String path = AUDIO_PATH + filename;

        FileHandle file = Gdx.files.internal(path);

        if (!file.exists()) {

            Gdx.app.log(
                TAG,
                "Missing SFX: " + path
            );

            unavailableSounds.add(filename);

            return null;
        }

        try {

            Sound sound = Gdx.audio.newSound(file);

            sounds.put(
                filename,
                sound
            );

            return sound;

        } catch (RuntimeException exception) {

            Gdx.app.error(
                TAG,
                "Failed to load SFX: " + path,
                exception
            );

            unavailableSounds.add(filename);

            return null;
        }
    }

    // =========================
    // PLAY SOUND EFFECTS
    // =========================

    public void playSfx(String name) {

        String filename = resolveSoundFile(name);

        if (filename == null) {
            return;
        }

        Sound sound = loadSound(filename);

        if (sound != null) {

            sound.play(soundVolume);
        }
    }

    // =========================
    // OBSERVER PATTERN
    // =========================

    @Override
    public void onEvent(
        PlayerStats stats,
        PlayerStats.Event event
    ) {

        switch (event) {

            case COIN_COLLECTED ->

                playSfx("coin");

            case KEY_COLLECTED ->

                playSfx("key");

            case CHEST_OPENED ->

                playSfx("chest");

            case HEART_COLLECTED ->

                playSfx("heal");

            case BANANA_UNLOCKED, ACORN_UNLOCKED ->

                playSfx("weapon_unlock");

            case SECRET_COLLECTIBLE_ACQUIRED ->

                playSfx("achievement");

            case STAGE_COMPLETED ->

                playSfx("level_complete");

            case GAME_OVER ->

                playSfx("game_over");

            default -> {

                // No dedicated sound for this event.
            }
        }
    }

    // =========================
    // VOLUME CONFIGURATION
    // =========================

    public void setMusicVolume(float volume) {

        musicVolume = Math.max(
            0f,
            Math.min(1f, volume)
        );

        if (currentMusic != null) {

            currentMusic.setVolume(musicVolume);
        }
    }

    public void setSoundVolume(float volume) {

        soundVolume = Math.max(
            0f,
            Math.min(1f, volume)
        );
    }

    public float getMusicVolume() {

        return musicVolume;
    }

    public float getSoundVolume() {

        return soundVolume;
    }

    // =========================
    // RESOURCE CLEANUP
    // =========================

    public void dispose() {

        stopMusic();

        for (Sound sound : sounds.values()) {

            sound.dispose();
        }

        sounds.clear();

        unavailableSounds.clear();
    }
}
