package com.uiescape.backend.controller;

import com.uiescape.backend.service.ApiException;
import com.uiescape.backend.service.InputValidator;
import com.uiescape.backend.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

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

        return ResponseEntity.ok(
                userService.login(username, password)
        );
    }
}