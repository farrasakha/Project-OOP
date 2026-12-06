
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

    private boolean reauthRequired;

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

        reset();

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

                    account = json.getString(
                        "username"
                    );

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

                        String token = json.getString(
                            "token",
                            ""
                        );

                        if (token.isBlank()) {

                            callback.complete(
                                null,
                                "Backend belum memberikan session token."
                            );

                            return;
                        }

                        session = new AccountSession(
                            userId,
                            account,
                            true,
                            token
                        );

                        serverHighest = highest;

                        cachedProgress =
                            new Progress(highest, false);

                        reauthRequired = false;

                        syncError = "";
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
            Math.min(
                Level.getStageCount(),
                completed
            )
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

        if (reauthRequired) {

            callback.complete(
                null,
                ApiClient.SESSION_ERROR
            );

            return;
        }

        int requestGeneration = generation;

        api.get(
            "/api/progress/" + session.userId(),
            session.token(),

            (json, error) -> {

                if (requestGeneration != generation) {
                    return;
                }

                // Authentication failure must not
                // be treated as an ordinary network error.

                if (ApiClient.SESSION_ERROR.equals(error)) {

                    reset();

                    callback.complete(
                        null,
                        "Sesi tidak valid. Silakan login kembali."
                    );

                    return;
                }

                try {

                    if (error == null) {

                        UUID responseUserId =
                            UUID.fromString(
                                json.getString("userId")
                            );

                        if (!session.userId()
                            .equals(responseUserId)) {

                            throw new IllegalArgumentException(
                                "Invalid account"
                            );
                        }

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

                        syncError = "";

                    } else {

                        syncError =
                            "Server terputus. Menggunakan cadangan.";
                    }

                    cachedProgress = merge(

                        new Progress(
                            serverHighest,
                            false
                        ),

                        readBackup()
                    );

                    writeBackup(cachedProgress);

                } catch (RuntimeException exception) {

                    callback.complete(
                        null,
                        "Gagal membaca progress akun."
                    );

                    return;
                }

                callback.complete(
                    cachedProgress,
                    null
                );

                // Retry pending progress after
                // a successful authenticated login.

                if (requestGeneration == generation
                    && error == null
                    && cachedProgress.completedStages()
                    > serverHighest) {

                    syncProgress();
                }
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

            // Save locally before HTTP request.

            writeBackup(updated);

            cachedProgress = updated;

        } catch (RuntimeException exception) {

            callback.complete(
                null,
                "Gagal menyimpan cadangan progress."
            );

            return;
        }

        if (reauthRequired) {

            syncError =
                "Progress lokal aman. Logout dan login kembali.";

        } else if (
            updated.completedStages()
                > previousCompleted
        ) {

            syncProgress();
        }

        // Local save success allows the game
        // to continue without waiting for HTTP.

        callback.complete(
            cachedProgress,
            null
        );
    }

    // =========================
    // SERVER SYNCHRONIZATION
    // =========================

    public void syncProgress() {

        if (session == null || syncing) {

            return;
        }

        if (reauthRequired) {

            syncError =
                "Progress lokal aman. Logout dan login kembali.";

            return;
        }

        if (cachedProgress.completedStages()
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
            new JsonValue(
                session.userId().toString()
            )
        );

        body.addChild(
            "level",
            new JsonValue((long) requestedLevel)
        );

        api.post(
            "/api/progress",
            body,
            session.token(),

            (json, error) -> {

                if (requestGeneration != generation) {
                    return;
                }

                syncing = false;

                if (ApiClient.SESSION_ERROR.equals(error)) {

                    reauthRequired = true;

                    syncError =
                        "Progress lokal aman. Logout dan login kembali.";

                    return;
                }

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

                    Progress confirmedProgress = merge(
                        cachedProgress,
                        new Progress(highest, false)
                    );

                    writeBackup(confirmedProgress);

                    serverHighest = Math.max(
                        serverHighest,
                        highest
                    );

                    cachedProgress =
                        confirmedProgress;

                } catch (RuntimeException exception) {

                    syncError =
                        "Gagal memverifikasi progress server.";

                    return;
                }

                syncError = "";

                // Synchronize another completed
                // stage if it was saved during HTTP.

                if (cachedProgress.completedStages()
                    > serverHighest) {

                    syncProgress();
                }
            }
        );
    }

    // =========================
    // SAVE STATUS
    // =========================

    public String getSyncStatus() {

        if (reauthRequired) {

            return "Sesi berakhir. Logout dan login kembali.";
        }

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

    // =========================
    // SESSION
    // =========================

    public AccountSession getSession() {

        return session;
    }

    public void reset() {

        generation++;

        AccountSession oldSession = session;

        session = null;

        cachedProgress =
            new Progress(0, false);

        serverHighest = 0;

        syncing = false;

        reauthRequired = false;

        syncError = "";

        if (oldSession != null
            && oldSession.online()) {

            api.logout(
                oldSession.token()
            );
        }
    }
}
