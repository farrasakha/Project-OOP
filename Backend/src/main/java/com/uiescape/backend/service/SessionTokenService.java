package com.uiescape.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionTokenService {

    private static final Duration SESSION_DURATION =
            Duration.ofHours(8);

    private final SecureRandom random =
            new SecureRandom();

    private final ConcurrentHashMap<String, Session> sessions =
            new ConcurrentHashMap<>();

    private record Session(
            UUID userId,
            Instant expiresAt
    ) {
    }

    public String createToken(UUID userId) {

        Instant now = Instant.now();

        sessions.entrySet().removeIf(entry ->
                !now.isBefore(entry.getValue().expiresAt())
        );

        String token;

        Session session = new Session(
                userId,
                now.plus(SESSION_DURATION)
        );

        do {

            byte[] bytes = new byte[32];

            random.nextBytes(bytes);

            token = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(bytes);

        } while (sessions.putIfAbsent(token, session) != null);

        return token;
    }

    private String extractToken(String authorization) {

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {

            throw unauthorized();
        }

        String token = authorization.substring(7).trim();

        if (token.isEmpty()) {

            throw unauthorized();
        }

        return token;
    }

    public UUID authenticate(String authorization) {

        String token = extractToken(authorization);

        Session session = sessions.get(token);

        if (session == null) {

            throw unauthorized();
        }

        if (!Instant.now().isBefore(session.expiresAt())) {

            sessions.remove(token, session);

            throw unauthorized();
        }

        return session.userId();
    }

    public void requireOwner(
            String authorization,
            UUID requestedUserId
    ) {

        UUID authenticatedUserId =
                authenticate(authorization);

        if (!authenticatedUserId.equals(requestedUserId)) {

            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Akses akun ditolak"
            );
        }
    }

    public void revoke(String authorization) {

        String token = extractToken(authorization);

        sessions.remove(token);
    }

    private ApiException unauthorized() {

        return new ApiException(
                HttpStatus.UNAUTHORIZED,
                "Sesi tidak valid. Silakan login kembali."
        );
    }
}