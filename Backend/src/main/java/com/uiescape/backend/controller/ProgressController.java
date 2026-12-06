package com.uiescape.backend.controller;

import com.uiescape.backend.service.InputValidator;
import com.uiescape.backend.service.ProgressService;
import com.uiescape.backend.service.SessionTokenService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    @Autowired
    private SessionTokenService sessionTokenService;

    @GetMapping("/{userId}")
    public ResponseEntity<?> getProgress(

            @PathVariable("userId")
            String userId,

            @RequestHeader(
                    value = "Authorization",
                    required = false
            )
            String authorization
    ) {

        sessionTokenService.authenticate(authorization);

        UUID id = InputValidator.requireUuid(userId);

        sessionTokenService.requireOwner(
                authorization,
                id
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(progressService.getProgress(id));
    }

    @PostMapping
    public ResponseEntity<?> saveProgress(

            @RequestBody
            Map<String, Object> request,

            @RequestHeader(
                    value = "Authorization",
                    required = false
            )
            String authorization
    ) {

        sessionTokenService.authenticate(authorization);

        UUID userId = InputValidator.requireUuid(
                request.get("userId")
        );

        sessionTokenService.requireOwner(
                authorization,
                userId
        );

        int level = InputValidator.requireLevel(
                request.get("level")
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(progressService.saveProgress(
                        userId,
                        level
                ));
    }
}