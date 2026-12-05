package com.uiescape.backend.service;

import com.uiescape.backend.model.User;
import com.uiescape.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // Dummy hash for failed login timing
    private final String dummyHash = passwordEncoder.encode(
            UUID.randomUUID().toString()
    );

    public Map<String, Object> register(
            String username,
            String password
    ) {

        username = username.strip();

        validateUsername(username);
        validatePassword(password);

        if (userRepository.existsByUsername(username)) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Username sudah digunakan"
            );
        }

        String passwordHash = passwordEncoder.encode(password);

        User user = new User(username, passwordHash);

        try {

            User savedUser = userRepository.saveAndFlush(user);

            return toResponse(savedUser);

        } catch (DataIntegrityViolationException e) {

            if (userRepository.existsByUsername(username)) {

                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "Username sudah digunakan"
                );
            }

            throw e;
        }
    }

    public Map<String, Object> login(
            String username,
            String password
    ) {

        username = username.strip();

        if (!isValidPassword(password)) {
            throw invalidLogin();
        }

        User user = userRepository
                .findByUsername(username)
                .orElse(null);

        String hashToCheck = user == null
                ? dummyHash
                : user.getPasswordHash();

        boolean passwordMatches = passwordEncoder.matches(
                password,
                hashToCheck
        );

        if (user == null || !passwordMatches) {
            throw invalidLogin();
        }

        return toResponse(user);
    }

    public User getUserById(UUID userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "User tidak ditemukan"
                ));
    }

    private void validateUsername(String username) {

        if (username.length() < 3
                || username.length() > 20) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Username harus 3-20 karakter"
            );
        }
    }

    private boolean isValidPassword(String password) {

        return password.length() >= 4
                && password.getBytes(
                StandardCharsets.UTF_8
        ).length <= 72
                && password.indexOf('\0') < 0;
    }

    private void validatePassword(String password) {

        if (!isValidPassword(password)) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Password minimal 4 karakter, "
                            + "maksimal 72 byte UTF-8, "
                            + "dan tidak boleh mengandung karakter null"
            );
        }
    }

    private ApiException invalidLogin() {

        return new ApiException(
                HttpStatus.UNAUTHORIZED,
                "Username atau password salah"
        );
    }

    private Map<String, Object> toResponse(User user) {

        return Map.of(
                "userId", user.getId(),
                "username", user.getUsername(),
                "highestLevel", user.getHighestLevel()
        );
    }
}