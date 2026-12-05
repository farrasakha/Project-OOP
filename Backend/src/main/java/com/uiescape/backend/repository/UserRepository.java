package com.uiescape.backend.repository;

import com.uiescape.backend.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository
        extends JpaRepository<User, UUID> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query("""
            UPDATE GameUser u
            SET u.highestLevel = :level
            WHERE u.id = :userId
            AND u.highestLevel < :level
            """)
    int increaseHighestLevel(
            @Param("userId") UUID userId,
            @Param("level") int level
    );
}