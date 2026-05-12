package com.fintech.account.repository;

import com.fintech.account.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * AccountRepository — Database access for Account entity.
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {

    /**
     * Find all accounts belonging to a user.
     * Used for listing all accounts of logged-in user.
     */
    List<Account> findByUserId(UUID userId);

    /**
     * Find account by account number.
     * Used during transfers to validate destination account.
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * Check if account number already exists.
     * Used during account creation to ensure uniqueness.
     */
    boolean existsByAccountNumber(String accountNumber);

    /**
     * Find account by ID and userId.
     * Ensures users can only access their own accounts.
     */
    Optional<Account> findByIdAndUserId(UUID id, UUID userId);
}