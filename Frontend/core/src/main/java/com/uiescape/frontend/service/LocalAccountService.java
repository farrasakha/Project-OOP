package com.uiescape.frontend.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

import com.uiescape.frontend.level.Level;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.nio.charset.StandardCharsets;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;

public class LocalAccountService
    implements AuthService, ProgressService {

    private static final String TAG =
        "LocalAccountService";

    private static final int ITERATIONS =
        600_000;

    private final Preferences preferences;

    private final SecureRandom random =
        new SecureRandom();

    private final HexFormat hex =
        HexFormat.of();

    // =========================
    // CONSTRUCTOR
    // =========================

    public LocalAccountService() {

        preferences = Gdx.app.getPreferences(
            "ui_escape_accounts_v1"
        );
    }

    // =========================
    // ACCOUNT VALIDATION
    // =========================

    private String normalize(String username) {

        return username == null

            ? ""

            : username.trim()
            .toLowerCase(Locale.ROOT);
    }

    private boolean validUsername(String username) {

        return username.matches(
            "[a-z0-9_]{3,20}"
        );
    }

    private boolean validPassword(String password) {

        return password != null

            && password.length() >= 8

            && password.length() <= 64

            && password.getBytes(
            StandardCharsets.UTF_8
        ).length <= 72

            && password.indexOf('\0') < 0;
    }

    private String prefix(String username) {

        return "account."
            + username
            + ".";
    }

    private boolean accountExists(String username) {

        return preferences.contains(
            prefix(username) + "hash"
        );
    }

    // =========================
    // PASSWORD HASHING
    // =========================

    private byte[] hashPassword(
        String password,
        byte[] salt
    ) throws GeneralSecurityException {

        char[] chars =
            password.toCharArray();

        PBEKeySpec spec = new PBEKeySpec(
            chars,
            salt,
            ITERATIONS,
            256
        );

        Arrays.fill(chars, '\0');

        try {

            return SecretKeyFactory
                .getInstance(
                    "PBKDF2WithHmacSHA256"
                )
                .generateSecret(spec)
                .getEncoded();

        } finally {

            spec.clearPassword();
        }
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

        String account =
            normalize(username);

        if (!validUsername(account)) {

            callback.complete(
                null,
                "Username harus 3-20 huruf, angka, atau _"
            );

            return;
        }

        if (!validPassword(password)) {

            callback.complete(
                null,
                "Password harus 8-64 karakter, maksimal 72 byte"
            );

            return;
        }

        if (accountExists(account)) {

            callback.complete(
                null,
                "Username sudah digunakan"
            );

            return;
        }

        try {

            byte[] salt = new byte[16];

            random.nextBytes(salt);

            byte[] hash = hashPassword(
                password,
                salt
            );

            String key =
                prefix(account);

            preferences.putString(
                key + "salt",
                hex.formatHex(salt)
            );

            preferences.putString(
                key + "hash",
                hex.formatHex(hash)
            );

            preferences.putInteger(
                key + "completed",
                0
            );

            preferences.putBoolean(
                key + "hiddenTreasure",
                false
            );

            preferences.flush();

        } catch (
            GeneralSecurityException
            | RuntimeException e
        ) {

            Gdx.app.error(
                TAG,
                "Register failed",
                e
            );

            callback.complete(
                null,
                "Gagal menyimpan akun"
            );

            return;
        }

        callback.complete(
            account,
            null
        );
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

        String account =
            normalize(username);

        if (!validUsername(account)

            || !validPassword(password)

            || !accountExists(account)) {

            callback.complete(
                null,
                "Username atau password salah"
            );

            return;
        }

        boolean valid;

        try {

            String key =
                prefix(account);

            byte[] salt = hex.parseHex(

                preferences.getString(
                    key + "salt",
                    ""
                )
            );

            byte[] savedHash = hex.parseHex(

                preferences.getString(
                    key + "hash",
                    ""
                )
            );

            byte[] enteredHash =
                hashPassword(
                    password,
                    salt
                );

            valid = MessageDigest.isEqual(
                savedHash,
                enteredHash
            );

        } catch (
            GeneralSecurityException
            | RuntimeException e
        ) {

            callback.complete(
                null,
                "Data akun tidak dapat dibaca"
            );

            return;
        }

        if (!valid) {

            callback.complete(
                null,
                "Username atau password salah"
            );

            return;
        }

        callback.complete(
            account,
            null
        );
    }

    // =========================
    // READ PROGRESS
    // =========================

    private Progress readProgress(
        String username
    ) {

        String key =
            prefix(username);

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

        boolean hiddenTreasure =
            preferences.getBoolean(
                key + "hiddenTreasure",
                false
            );

        return new Progress(
            completed,
            hiddenTreasure
        );
    }

    // =========================
    // LOAD PROGRESS
    // =========================

    @Override
    public void load(
        String username,
        ServiceCallback<Progress> callback
    ) {

        String account =
            normalize(username);

        if (!accountExists(account)) {

            callback.complete(
                null,
                "Akun tidak ditemukan"
            );

            return;
        }

        Progress result;

        try {

            result =
                readProgress(account);

        } catch (RuntimeException e) {

            callback.complete(
                null,
                "Gagal membaca progress"
            );

            return;
        }

        callback.complete(
            result,
            null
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

        String account =
            normalize(username);

        if (!accountExists(account)

            || requested == null

            || requested.completedStages() < 0

            || requested.completedStages()
            > Level.getStageCount()) {

            callback.complete(
                null,
                "Progress tidak valid"
            );

            return;
        }

        Progress result;

        try {

            Progress previous =
                readProgress(account);

            // Prevent skipping unfinished stages.

            if (requested.completedStages()

                > previous.completedStages() + 1) {

                callback.complete(
                    null,
                    "Tidak boleh melewati stage"
                );

                return;
            }

            int completed = Math.max(
                previous.completedStages(),
                requested.completedStages()
            );

            boolean hiddenTreasure =
                previous.hiddenTreasure()

                    || requested.hiddenTreasure();

            String key =
                prefix(account);

            preferences.putInteger(
                key + "completed",
                completed
            );

            preferences.putBoolean(
                key + "hiddenTreasure",
                hiddenTreasure
            );

            preferences.flush();

            result = new Progress(
                completed,
                hiddenTreasure
            );

        } catch (RuntimeException e) {

            Gdx.app.error(
                TAG,
                "Save failed",
                e
            );

            callback.complete(
                null,
                "Gagal menyimpan progress"
            );

            return;
        }

        callback.complete(
            result,
            null
        );
    }
}
