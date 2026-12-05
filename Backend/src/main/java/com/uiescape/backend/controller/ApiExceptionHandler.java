package com.uiescape.backend.controller;

import com.uiescape.backend.service.ApiException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<?> handleApiException(
            ApiException e
    ) {

        return ResponseEntity
                .status(e.getStatus())
                .body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handleInvalidJson(
            HttpMessageNotReadableException e
    ) {

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "error",
                        "JSON request tidak valid atau body kosong"
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleUnexpectedException(
            Exception e
    ) {

        if (e instanceof ErrorResponse errorResponse) {

            int status = errorResponse
                    .getStatusCode()
                    .value();

            return ResponseEntity
                    .status(status)
                    .body(Map.of(
                            "error",
                            messageForStatus(status)
                    ));
        }

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error",
                        "Terjadi kesalahan pada server"
                ));
    }

    public static String messageForStatus(int status) {

        return switch (status) {
            case 400 -> "Request tidak valid";
            case 401 -> "Autentikasi gagal";
            case 403 -> "Akses ditolak";
            case 404 -> "Endpoint atau data tidak ditemukan";
            case 405 -> "HTTP method tidak diizinkan";
            case 415 -> "Content-Type tidak didukung";
            default -> status >= 500
                    ? "Terjadi kesalahan pada server"
                    : "Request gagal";
        };
    }
}