package com.uiescape.backend.controller;

import com.uiescape.backend.service.InputValidator;
import com.uiescape.backend.service.ProgressService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/progress")
@CrossOrigin(origins = "*")
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    @GetMapping("/{userId}")
    public ResponseEntity<?> getProgress(
            @PathVariable("userId") String userId
    ) {

        UUID id = InputValidator.requireUuid(userId);

        return ResponseEntity.ok(
                progressService.getProgress(id)
        );
    }

    @PostMapping
    public ResponseEntity<?> saveProgress(
            @RequestBody Map<String, Object> request
    ) {

        UUID userId = InputValidator.requireUuid(
                request.get("userId")
        );

        int level = InputValidator.requireLevel(
                request.get("level")
        );

        return ResponseEntity.ok(
                progressService.saveProgress(
                        userId,
                        level
                )
        );
    }
}