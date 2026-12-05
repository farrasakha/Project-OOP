package com.uiescape.backend.service;

import com.uiescape.backend.model.User;
import com.uiescape.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class ProgressService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Transactional(readOnly = true)
    public Map<String, Object> getProgress(UUID userId) {

        User user = userService.getUserById(userId);

        return Map.of(
                "userId", user.getId(),
                "highestLevel", user.getHighestLevel()
        );
    }

    @Transactional
    public Map<String, Object> saveProgress(
            UUID userId,
            int level
    ) {

        if (level < 1 || level > GameConstants.MAX_LEVEL) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Level harus antara 1 dan "
                            + GameConstants.MAX_LEVEL
            );
        }

        userRepository.increaseHighestLevel(
                userId,
                level
        );

        User user = userService.getUserById(userId);

        return Map.of(
                "highestLevel", user.getHighestLevel()
        );
    }
}