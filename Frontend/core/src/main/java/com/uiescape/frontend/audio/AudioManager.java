
package com.uiescape.frontend.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

import com.uiescape.frontend.player.PlayerStats;

import java.util.EnumMap;
import java.util.Map;

public class AudioManager
    implements PlayerStats.EventListener, Disposable {

    // =========================
    // AUDIO TYPES
    // =========================

    public enum Bgm {

        MENU("audio/bgm/menu.ogg"),

        GAMEPLAY("audio/bgm/gameplay.ogg");

        private final String path;

        Bgm(String path) {
            this.path = path;
        }

        public String getPath() {
            return path;
        }
    }

    public enum Sfx {

        COIN("audio/sfx/coin.wav"),

        KEY("audio/sfx/key.wav"),

        CHEST("audio/sfx/chest.wav"),

        HEART("audio/sfx/heart.wav"),

        DAMAGE("audio/sfx/damage.wav"),

        GAME_OVER("audio/sfx/game_over.wav"),

        WEAPON_UNLOCK("audio/sfx/weapon_unlock.wav"),

        WEAPON_SWITCH("audio/sfx/weapon_switch.wav"),

        MAP("audio/sfx/map.wav"),

        ACHIEVEMENT("audio/sfx/achievement.wav"),

        STAGE_COMPLETE("audio/sfx/stage_complete.wav"),

        SHOOT("audio/sfx/shoot.wav");

        private final String path;

        Sfx(String path) {
            this.path = path;
        }

        public String getPath() {
            return path;
        }
    }

    // =========================
    // AUDIO RESOURCES
    // =========================

    private final Map<Bgm, Music> musicTracks =
        new EnumMap<>(Bgm.class);

    private final Map<Sfx, Sound> soundEffects =
        new EnumMap<>(Sfx.class);

    private Music currentMusic;

    private Bgm currentBgm;

    private PlayerStats observedStats;

    private float musicVolume = 0.5f;

    private float soundVolume = 0.7f;

    private boolean musicPaused;

    private boolean disposed;

    // =========================
    // CONSTRUCTOR
    // =========================

    public AudioManager() {

        loadMusic();

        loadSounds();
    }

    // =========================
    // SAFE AUDIO LOADING
    // =========================

    private void loadMusic() {

        for (Bgm type : Bgm.values()) {

            if (!assetExists(type.getPath())) {
                logMissing(type.getPath());
                continue;
            }

            Music music = null;

            try {

                music = Gdx.audio.newMusic(
                    Gdx.files.internal(
                        type.getPath()
                    )
                );

                music.setLooping(true);

                music.setVolume(musicVolume);

                musicTracks.put(type, music);

            } catch (RuntimeException exception) {

                if (music != null) {
                    music.dispose();
                }

                logError(
                    type.getPath(),
                    exception
                );
            }
        }
    }

    private void loadSounds() {

        for (Sfx type : Sfx.values()) {

            if (!assetExists(type.getPath())) {

                logMissing(type.getPath());

                continue;
            }

            try {

                Sound sound = Gdx.audio.newSound(
                    Gdx.files.internal(
                        type.getPath()
                    )
                );

                soundEffects.put(type, sound);

            } catch (RuntimeException exception) {

                logError(
                    type.getPath(),
                    exception
                );
            }
        }
    }

    private boolean assetExists(String path) {

        return Gdx.files != null

            && Gdx.audio != null

            && Gdx.files.internal(path).exists();
    }

    private void logMissing(String path) {

        if (Gdx.app != null) {

            Gdx.app.log(
                "AudioManager",
                "Optional audio missing: " + path
            );
        }
    }

    private void logError(
        String path,
        RuntimeException exception
    ) {

        if (Gdx.app != null) {

            Gdx.app.error(
                "AudioManager",
                "Unable to load audio: " + path,
                exception
            );
        }
    }

    // =========================
    // OBSERVER REGISTRATION
    // =========================

    public void attach(PlayerStats stats) {

        if (disposed || observedStats == stats) {

            return;
        }

        detach();

        observedStats = stats;

        if (observedStats != null) {

            observedStats.addEventListener(this);
        }
    }

    public void detach() {

        if (observedStats != null) {

            observedStats.removeEventListener(this);

            observedStats = null;
        }
    }

    public boolean isAttachedTo(PlayerStats stats) {

        return stats != null

            && observedStats == stats;
    }

    // =========================
    // BACKGROUND MUSIC
    // =========================

    public void playMenuMusic() {

        playMusic(Bgm.MENU);
    }

    public void playGameplayMusic() {

        playMusic(Bgm.GAMEPLAY);
    }

    private void playMusic(Bgm type) {

        if (disposed) {

            return;
        }

        Music nextMusic = musicTracks.get(type);

        if (currentBgm == type
            && currentMusic != null) {

            resumeMusic();

            return;
        }

        stopMusic();

        currentBgm = type;

        currentMusic = nextMusic;

        if (currentMusic != null) {

            currentMusic.setVolume(musicVolume);

            currentMusic.setLooping(true);

            currentMusic.play();
        }
    }

    public void pauseMusic() {

        if (disposed || musicPaused) {

            return;
        }

        musicPaused = true;

        if (currentMusic != null
            && currentMusic.isPlaying()) {

            currentMusic.pause();
        }
    }

    public void resumeMusic() {

        if (disposed || !musicPaused) {

            return;
        }

        musicPaused = false;

        if (currentMusic != null) {

            currentMusic.play();
        }
    }

    public void stopMusic() {

        if (currentMusic != null) {

            currentMusic.stop();
        }

        currentMusic = null;

        currentBgm = null;

        musicPaused = false;
    }

    // =========================
    // SOUND EFFECTS
    // =========================

    public void playSound(Sfx type) {

        if (disposed || type == null) {

            return;
        }

        Sound sound = soundEffects.get(type);

        if (sound != null) {

            sound.play(soundVolume);
        }
    }

    public void playShootSound() {

        playSound(Sfx.SHOOT);
    }

    // =========================
    // OBSERVER CALLBACK
    // =========================

    @Override
    public void onEvent(
        PlayerStats stats,
        PlayerStats.Event event
    ) {

        if (disposed
            || stats != observedStats
            || event == null) {

            return;
        }

        Sfx sound = soundForEvent(event);

        if (sound != null) {

            playSound(sound);
        }
    }

    public static Sfx soundForEvent(
        PlayerStats.Event event
    ) {

        if (event == null) {

            return null;
        }

        return switch (event) {

            case COIN_COLLECTED ->
                Sfx.COIN;

            case KEY_COLLECTED ->
                Sfx.KEY;

            case KEY_USED ->
                null;

            case CHEST_OPENED ->
                Sfx.CHEST;

            case HEART_COLLECTED ->
                Sfx.HEART;

            case DAMAGE_TAKEN ->
                Sfx.DAMAGE;

            case GAME_OVER ->
                Sfx.GAME_OVER;

            case BANANA_UNLOCKED, ACORN_UNLOCKED ->
                Sfx.WEAPON_UNLOCK;

            case WEAPON_SWITCHED ->
                Sfx.WEAPON_SWITCH;

            case MAP_ACQUIRED ->
                Sfx.MAP;

            case SECRET_COLLECTIBLE_ACQUIRED ->
                Sfx.ACHIEVEMENT;

            case STAGE_COMPLETED ->
                Sfx.STAGE_COMPLETE;
        };
    }

    // =========================
    // VOLUME CONTROL
    // =========================

    public void setMusicVolume(float volume) {

        musicVolume = clampVolume(volume);

        if (currentMusic != null) {

            currentMusic.setVolume(musicVolume);
        }
    }

    public void setSoundVolume(float volume) {

        soundVolume = clampVolume(volume);
    }

    private float clampVolume(float volume) {

        if (Float.isNaN(volume)) {

            return 0f;
        }

        return Math.max(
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

    public boolean isMusicPaused() {

        return musicPaused;
    }

    public boolean isDisposed() {

        return disposed;
    }

    public int getLoadedMusicCount() {

        return musicTracks.size();
    }

    public int getLoadedSoundCount() {

        return soundEffects.size();
    }

    // =========================
    // RESOURCE CLEANUP
    // =========================

    @Override
    public void dispose() {

        if (disposed) {

            return;
        }

        detach();

        stopMusic();

        for (Music music : musicTracks.values()) {

            music.dispose();
        }

        for (Sound sound : soundEffects.values()) {

            sound.dispose();
        }

        musicTracks.clear();

        soundEffects.clear();

        disposed = true;
    }
}
