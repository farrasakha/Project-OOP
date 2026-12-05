package com.uiescape.frontend.service;

import java.util.UUID;

public record AccountSession(
    UUID userId,
    String username,
    boolean online
) {
}
