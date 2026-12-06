package com.uiescape.backend.controller;

import com.uiescape.backend.service.ApiException;
import com.uiescape.backend.service.InputValidator;
import com.uiescape.backend.service.UserService;
import com.uiescape.backend.service.SessionTokenService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private SessionTokenService sessionTokenService;

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody Map<String, Object> request
    ) {

        try {

            String username = InputValidator.requireString(
                    request.get("username"),
                    "username"
            );

            String password = InputValidator.requireString(
                    request.get("password"),
                    "password"
            );

            Map<String, Object> response =
                    userService.register(username, password);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (ApiException e) {

            return ResponseEntity
                    .status(e.getStatus())
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, Object> request
    ) {

        String username = InputValidator.requireString(
                request.get("username"),
                "username"
        );

        String password = InputValidator.requireString(
                request.get("password"),
                "password"
        );

        Map<String, Object> account =
                userService.login(username, password);

        UUID userId = UUID.fromString(
                account.get("userId").toString()
        );

        String token =
                sessionTokenService.createToken(userId);

        Map<String, Object> response =
                new HashMap<>(account);

        response.put("token", token);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader(
                    value = "Authorization",
                    required = false
            ) String authorization
    ) {

        sessionTokenService.authenticate(authorization);

        sessionTokenService.revoke(authorization);

        return ResponseEntity.ok(
                Map.of("status", "ok")
        );
    }
}