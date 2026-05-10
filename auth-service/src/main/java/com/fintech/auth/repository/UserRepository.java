package com.fintech.auth.repository;

import com.fintech.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * UserRepository — Database access for User entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Find user by email address.
     * Used during login to look up the user.
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if email already exists.
     * Used during registration to prevent duplicates.
     */
    boolean existsByEmail(String email);
}