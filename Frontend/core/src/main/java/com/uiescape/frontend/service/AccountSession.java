
package com.uiescape.frontend.service;

import java.util.UUID;

public record AccountSession(

    UUID userId,
    String username,
    boolean online,
    String token

) {

    @Override
    public String toString() {

        return "AccountSession[userId=" + userId
            + ", username=" + username
            + ", online=" + online
            + "]";
    }
}
