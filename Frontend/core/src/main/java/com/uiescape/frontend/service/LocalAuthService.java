
package com.uiescape.frontend.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

import java.security.SecureRandom;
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
    public String login(
        String username,
        String password
    ) {

        username = normalize(username);

        if (username.isEmpty()
            || password == null
            || password.isEmpty()) {

            return "Username dan password wajib diisi.";
        }

        String key = "account." + username;

        if (!preferences.contains(key)) {
            return "Akun tidak ditemukan.";
        }

        String salt = preferences.getString(
            key + ".salt"
        );

        String savedHash =
            preferences.getString(key);

        if (!savedHash.equals(
            hash(password, salt)
        )) {
            return "Password salah.";
        }

        currentUser = username;

        return null;
    }

    @Override
    public String register(
        String username,
        String password
    ) {

        username = normalize(username);

        if (username.isEmpty()
            || password == null
            || password.isEmpty()) {

            return "Username dan password wajib diisi.";
        }

        if (!username.matches("[a-z0-9_]{3,24}")) {

            return "Username harus 3-24 huruf atau angka.";
        }

        if (password.length() < 6) {

            return "Password minimal 6 karakter.";
        }

        String key = "account." + username;

        if (preferences.contains(key)) {

            return "Username sudah digunakan.";
        }

        byte[] random = new byte[16];

        new SecureRandom().nextBytes(random);

        String salt = Base64.getEncoder()
            .encodeToString(random);

        preferences.putString(
            key + ".salt",
            salt
        );

        preferences.putString(
            key,
            hash(password, salt)
        );

        preferences.flush();

        currentUser = username;

        return null;
    }

    private String normalize(String username) {

        if (username == null) {
            return "";
        }

        return username.trim()
            .toLowerCase(Locale.ROOT);
    }

    private String hash(
        String password,
        String salt
    ) {

        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            Base64.getDecoder().decode(salt),
            210000,
            256
        );

        try {

            byte[] result = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .getEncoded();

            return Base64.getEncoder()
                .encodeToString(result);

        } catch (Exception exception) {

            throw new IllegalStateException(
                "Failed to process password",
                exception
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
