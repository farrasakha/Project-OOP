package com.uiescape.frontend.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.JsonValue;

import com.uiescape.frontend.level.Level;

import java.util.UUID;

public class OnlineAccountService
    implements AuthService, ProgressService {

    private final ApiClient api;

    private final Preferences preferences;

    private AccountSession session;

    private Progress cachedProgress =
        new Progress(0, false);

    private int serverHighest;

    private boolean syncing;

    private String syncError = "";

    private int generation;

    public OnlineAccountService(ApiClient api) {

        this.api = api;

        preferences = Gdx.app.getPreferences(
            "ui_escape_online_progress_v1"
        );
    }

    // =========================
    // AUTHENTICATION
    // =========================

    private JsonValue credentials(
        String username,
        String password
    ) {

        JsonValue body =
            new JsonValue(JsonValue.ValueType.object);

        body.addChild(
            "username",
            new JsonValue(username)
        );

        body.addChild(
            "password",
            new JsonValue(password)
        );

        return body;
    }

    @Override
    public void register(
        String username,
        String password,
        ServiceCallback<String> callback
    ) {

        authenticate(
            "/api/register",
            username,
            password,
            false,
            callback
        );
    }

    @Override
    public void login(
        String username,
        String password,
        ServiceCallback<String> callback
    ) {

        authenticate(
            "/api/login",
            username,
            password,
            true,
            callback
        );
    }

    private void authenticate(
        String path,
        String username,
        String password,
        boolean login,
        ServiceCallback<String> callback
    ) {

        int requestGeneration = generation;

        api.post(
            path,
            credentials(username, password),

            (json, error) -> {

                if (requestGeneration != generation) {
                    return;
                }

                if (error != null) {

                    callback.complete(null, error);
                    return;
                }

                String account;

                try {

                    UUID userId = UUID.fromString(
                        json.getString("userId")
                    );

                    account = json.getString("username");

                    int highest = json.getInt(
                        "highestLevel"
                    );

                    if (highest < 0
                        || highest > Level.getStageCount()) {

                        throw new IllegalArgumentException(
                            "Invalid highestLevel"
                        );
                    }

                    if (login) {

                        session = new AccountSession(
                            userId,
                            account,
                            true
                        );

                        serverHighest = highest;

                        cachedProgress =
                            new Progress(highest, false);
                    }

                } catch (RuntimeException exception) {

                    callback.complete(
                        null,
                        "Data akun dari server tidak valid."
                    );

                    return;
                }

                callback.complete(account, null);
            }
        );
    }

    // =========================
    // LOCAL BACKUP
    // =========================

    private String prefix() {

        return "online."
            + session.userId()
            + ".";
    }

    private Progress readBackup() {

        String key = prefix();

        int completed = preferences.getInteger(
            key + "completed",
            0
        );

        completed = Math.max(
            0,
            Math.min(Level.getStageCount(), completed)
        );

        boolean treasure = preferences.getBoolean(
            key + "hiddenTreasure",
            false
        );

        return new Progress(
            completed,
            treasure
        );
    }

    private void writeBackup(Progress progress) {

        String key = prefix();

        preferences.putInteger(
            key + "completed",
            progress.completedStages()
        );

        preferences.putBoolean(
            key + "hiddenTreasure",
            progress.hiddenTreasure()
        );

        preferences.flush();
    }

    private Progress merge(
        Progress first,
        Progress second
    ) {

        return new Progress(
            Math.max(
                first.completedStages(),
                second.completedStages()
            ),

            first.hiddenTreasure()
                || second.hiddenTreasure()
        );
    }

    private boolean validSession(String username) {

        return session != null
            && session.username().equals(username);
    }

    // =========================
    // LOAD PROGRESS
    // =========================

    @Override
    public void load(
        String username,
        ServiceCallback<Progress> callback
    ) {

        if (!validSession(username)) {

            callback.complete(
                null,
                "Sesi login tidak valid."
            );

            return;
        }

        int requestGeneration = generation;

        api.get(
            "/api/progress/" + session.userId(),

            (json, error) -> {

                if (requestGeneration != generation) {
                    return;
                }

                try {

                    if (error == null) {

                        int highest = json.getInt(
                            "highestLevel"
                        );

                        if (highest < 0
                            || highest > Level.getStageCount()) {

                            throw new IllegalArgumentException(
                                "Invalid progress"
                            );
                        }

                        serverHighest = Math.max(
                            serverHighest,
                            highest
                        );

                    } else {

                        // Use progress returned by login
                        // when the progress GET fails.

                        syncError =
                            "Server terputus. Menggunakan cadangan.";
                    }

                    cachedProgress = merge(
                        new Progress(serverHighest, false),
                        readBackup()
                    );

                    writeBackup(cachedProgress);

                } catch (RuntimeException exception) {

                    callback.complete(
                        null,
                        "Gagal membaca cadangan progress."
                    );

                    return;
                }

                callback.complete(
                    cachedProgress,
                    null
                );
            }
        );
    }

    // =========================
    // SAVE PROGRESS
    // =========================

    @Override
    public void save(
        String username,
        Progress requested,
        ServiceCallback<Progress> callback
    ) {

        if (!validSession(username)
            || requested == null
            || requested.completedStages() < 0
            || requested.completedStages()
            > Level.getStageCount()) {

            callback.complete(
                null,
                "Progress tidak valid."
            );

            return;
        }

        int previousCompleted =
            cachedProgress.completedStages();

        Progress updated = merge(
            cachedProgress,
            requested
        );

        try {

            // Persist locally before sending HTTP.

            writeBackup(updated);

            cachedProgress = updated;

        } catch (RuntimeException exception) {

            callback.complete(
                null,
                "Gagal menyimpan cadangan progress."
            );

            return;
        }

        // Achievement-only changes stay local.
        // POST only for new stage completion.

        if (updated.completedStages() > previousCompleted) {

            syncProgress();
        }

        callback.complete(
            cachedProgress,
            null
        );
    }

    // =========================
    // SERVER SYNCHRONIZATION
    // =========================

    public void syncProgress() {

        if (session == null
            || syncing
            || cachedProgress.completedStages()
            <= serverHighest) {

            return;
        }

        syncing = true;
        syncError = "";

        int requestGeneration = generation;

        int requestedLevel =
            cachedProgress.completedStages();

        JsonValue body =
            new JsonValue(JsonValue.ValueType.object);

        body.addChild(
            "userId",
            new JsonValue(session.userId().toString())
        );

        body.addChild(
            "level",
            new JsonValue((long) requestedLevel)
        );

        api.post(
            "/api/progress",
            body,

            (json, error) -> {

                if (requestGeneration != generation) {
                    return;
                }

                syncing = false;

                if (error != null) {

                    syncError =
                        "Progress tersimpan lokal. S: sinkronisasi.";

                    return;
                }

                try {

                    int highest = json.getInt(
                        "highestLevel"
                    );

                    if (highest < requestedLevel
                        || highest > Level.getStageCount()) {

                        throw new IllegalArgumentException(
                            "Invalid server progress"
                        );
                    }

                    serverHighest = Math.max(
                        serverHighest,
                        highest
                    );

                    cachedProgress = merge(
                        cachedProgress,
                        new Progress(serverHighest, false)
                    );

                    writeBackup(cachedProgress);

                } catch (RuntimeException exception) {

                    syncError =
                        "Gagal memverifikasi progress server.";

                    return;
                }

                syncError = "";

                // If another stage was completed
                // while this request was running.

                if (cachedProgress.completedStages()
                    > serverHighest) {

                    syncProgress();
                }
            }
        );
    }

    public String getSyncStatus() {

        if (syncing) {
            return "Menyinkronkan progress...";
        }

        if (!syncError.isEmpty()) {
            return syncError;
        }

        if (cachedProgress.completedStages()
            > serverHighest) {

            return "Progress lokal belum sinkron. Tekan S.";
        }

        return "Progress online tersimpan.";
    }

    public AccountSession getSession() {

        return session;
    }

    public void reset() {

        generation++;

        session = null;

        cachedProgress =
            new Progress(0, false);

        serverHighest = 0;

        syncing = false;

        syncError = "";
    }
}
