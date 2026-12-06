
package com.uiescape.frontend.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class HybridAccountService
    implements AuthService, ProgressService {

    public enum Mode {

        CONNECTING,
        ONLINE,
        OFFLINE
    }

    private final ApiClient api =
        new ApiClient();

    private final OnlineAccountService online =
        new OnlineAccountService(api);

    private final LocalAccountService offline =
        new LocalAccountService();

    private Mode mode = Mode.CONNECTING;

    private AccountSession offlineSession;

    private int generation;

    // =========================
    // SERVER HEALTH CHECK
    // =========================

    public void prepare(
        ServiceCallback<Mode> callback
    ) {

        if (mode != Mode.CONNECTING) {

            callback.complete(mode, null);

            return;
        }

        int requestGeneration = ++generation;

        api.health((json, error) -> {

            if (requestGeneration != generation) {

                return;
            }

            boolean available = false;

            try {

                available = error == null
                    && json != null
                    && "ok".equals(
                    json.getString("status", "")
                );

            } catch (RuntimeException ignored) {

                available = false;
            }

            mode = available

                ? Mode.ONLINE

                : Mode.OFFLINE;

            callback.complete(
                mode,
                null
            );
        });
    }

    // =========================
    // VALIDATION
    // =========================

    private String normalize(String username) {

        return username == null

            ? ""

            : username.trim()
            .toLowerCase(Locale.ROOT);
    }

    private String validate(
        String username,
        String password
    ) {

        if (mode == Mode.CONNECTING) {

            return "Sedang menghubungkan ke server.";
        }

        if (!username.matches("[a-z0-9_]{3,20}")) {

            return "Username harus 3-20 huruf, angka, atau _.";
        }

        if (password == null
            || password.length() < 8
            || password.length() > 64
            || password.getBytes(
            StandardCharsets.UTF_8
        ).length > 72
            || password.indexOf('\0') >= 0) {

            return "Password harus 8-64 karakter, maksimal 72 byte.";
        }

        return null;
    }

    // =========================
    // REGISTER
    // =========================

    @Override
    public void register(
        String username,
        String password,
        ServiceCallback<String> callback
    ) {

        String account = normalize(username);

        String error = validate(
            account,
            password
        );

        if (error != null) {

            callback.complete(null, error);

            return;
        }

        if (mode == Mode.ONLINE) {

            online.register(
                account,
                password,
                callback
            );

        } else {

            offline.register(
                account,
                password,
                callback
            );
        }
    }

    // =========================
    // LOGIN
    // =========================

    @Override
    public void login(
        String username,
        String password,
        ServiceCallback<String> callback
    ) {

        String account = normalize(username);

        String error = validate(
            account,
            password
        );

        if (error != null) {

            callback.complete(null, error);

            return;
        }

        if (mode == Mode.ONLINE) {

            online.login(
                account,
                password,
                callback
            );

        } else {

            offlineSession = null;

            int requestGeneration = generation;

            offline.login(
                account,
                password,

                (result, loginError) -> {

                    if (requestGeneration != generation) {

                        return;
                    }

                    if (loginError == null) {

                        offlineSession =
                            new AccountSession(

                                null,
                                result,
                                false,
                                null
                            );
                    }

                    callback.complete(
                        result,
                        loginError
                    );
                }
            );
        }
    }

    // =========================
    // SESSION VALIDATION
    // =========================

    private boolean validSession(String username) {

        AccountSession session =
            getSession();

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

        if (mode == Mode.ONLINE) {

            online.load(
                username,
                callback
            );

        } else {

            offline.load(
                username,
                callback
            );
        }
    }

    // =========================
    // SAVE PROGRESS
    // =========================

    @Override
    public void save(
        String username,
        Progress progress,
        ServiceCallback<Progress> callback
    ) {

        if (!validSession(username)) {

            callback.complete(
                null,
                "Sesi login tidak valid."
            );

            return;
        }

        if (mode == Mode.ONLINE) {

            online.save(
                username,
                progress,
                callback
            );

        } else {

            offline.save(
                username,
                progress,
                callback
            );
        }
    }

    // =========================
    // GETTERS
    // =========================

    public AccountSession getSession() {

        return mode == Mode.ONLINE

            ? online.getSession()

            : offlineSession;
    }

    public Mode getMode() {

        return mode;
    }

    public String getModeLabel() {

        return switch (mode) {

            case CONNECTING ->
                "Menghubungkan ke server...";

            case ONLINE ->
                "Mode online";

            case OFFLINE ->
                "Mode offline";
        };
    }

    public String getSaveStatus() {

        if (mode == Mode.ONLINE) {

            return online.getSyncStatus();
        }

        return "Progress offline tersimpan.";
    }

    // =========================
    // RETRY SYNCHRONIZATION
    // =========================

    public void retrySync() {

        if (mode == Mode.ONLINE) {

            online.syncProgress();
        }
    }

    // =========================
    // LOGOUT
    // =========================

    public void reset() {

        generation++;

        online.reset();

        offlineSession = null;

        mode = Mode.CONNECTING;
    }

    // =========================
    // CLEANUP
    // =========================

    public void dispose() {

        reset();

        api.close();
    }
}
