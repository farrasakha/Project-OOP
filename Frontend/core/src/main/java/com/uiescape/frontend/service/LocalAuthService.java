package com.uiescape.frontend.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Locale;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class LocalAuthService implements AuthService {

    private final Preferences preferences;

    private String currentUser;

    public LocalAuthService() {

        preferences = Gdx.app.getPreferences(
            "ui_escape_accounts"
        );
    }

    @Override
    public String register(
        String username,
        String password
    ) {

        username = normalize(username);

        if (!username.matches("[a-z0-9_]{3,24}")) {
            return "Invalid username.";
        }

        if (password == null || password.length() < 6) {
            return "Password must contain at least 6 characters.";
        }

        String key = "account." + username;

        if (preferences.contains(key)) {
            return "Username already exists.";
        }

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        byte[] hash = hashPassword(password, salt);

        preferences.putString(
            key,
            Base64.getEncoder().encodeToString(hash)
        );

        preferences.putString(
            key + ".salt",
            Base64.getEncoder().encodeToString(salt)
        );

        preferences.flush();

        currentUser = username;

        return null;
    }

    @Override
    public String login(
        String username,
        String password
    ) {

        username = normalize(username);

        String key = "account." + username;

        if (!preferences.contains(key)) {
            return "Invalid username or password.";
        }

        if (password == null) {
            return "Invalid username or password.";
        }

        try {

            byte[] salt = Base64.getDecoder().decode(
                preferences.getString(key + ".salt")
            );

            byte[] savedHash = Base64.getDecoder().decode(
                preferences.getString(key)
            );

            byte[] enteredHash = hashPassword(
                password,
                salt
            );

            if (!MessageDigest.isEqual(
                savedHash,
                enteredHash
            )) {
                return "Invalid username or password.";
            }

            currentUser = username;

            return null;

        } catch (IllegalArgumentException e) {

            return "Invalid account data.";
        }
    }

    private String normalize(String username) {

        return username == null
            ? ""
            : username.trim().toLowerCase(Locale.ROOT);
    }

    private byte[] hashPassword(
        String password,
        byte[] salt
    ) {

        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            salt,
            210000,
            256
        );

        try {

            return SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .getEncoded();

        } catch (Exception e) {

            throw new IllegalStateException(
                "Unable to hash password.",
                e
            );

        } finally {

            spec.clearPassword();
        }
    }

    @Override
    public String getCurrentUser() {

        return currentUser;
    }

    @Override
    public boolean isLoggedIn() {

        return currentUser != null;
    }

    @Override
    public void logout() {

        currentUser = null;
    }
}
