package com.uiescape.backend.service;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public final class InputValidator {

    private InputValidator() {
    }

    public static String requireString(Object value, String field) {

        if (!(value instanceof String text)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    field + " harus berupa teks"
            );
        }

        return text;
    }

    public static int requireInt(Object value, String field) {

        if (!(value instanceof Integer number)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    field + " harus berupa bilangan bulat"
            );
        }

        return number;
    }

    public static UUID requireUuid(Object value) {

        String text = requireString(value, "userId");

        try {
            UUID id = UUID.fromString(text);

            if (!id.toString().equalsIgnoreCase(text)) {
                throw new IllegalArgumentException();
            }

            return id;

        } catch (IllegalArgumentException e) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Format userId tidak valid"
            );
        }
    }

    public static int requireLevel(Object value) {

        int level = requireInt(value, "level");

        if (level < 1 || level > GameConstants.MAX_LEVEL) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Level harus antara 1 dan "
                            + GameConstants.MAX_LEVEL
            );
        }

        return level;
    }

    public static int requireNonNegative(
            Object value,
            String field
    ) {

        int number = requireInt(value, field);

        if (number < 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    field + " tidak boleh negatif"
            );
        }

        return number;
    }
}