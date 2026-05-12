package com.fintech.account.service;

import com.fintech.account.dto.AccountResponse;
import com.fintech.account.dto.BalanceResponse;
import com.fintech.account.dto.CreateAccountRequest;
import com.fintech.account.entity.Account;
import com.fintech.account.event.AccountEventPublisher;
import com.fintech.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * AccountService — Core business logic for account management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountEventPublisher eventPublisher;

    /**
     * Creates a new bank account for the user.
     * userId comes from X-User-Id header — injected by Gateway.
     */
    @Transactional
    public AccountResponse createAccount(String userId,
            CreateAccountRequest request) {

        Account account = Account.builder()
                .userId(UUID.fromString(userId))
                .accountNumber(generateAccountNumber())
                .accountType(request.getAccountType())
                .balance(request.getInitialDeposit())
                .currency(request.getCurrency())
                .status("ACTIVE")
                .build();

        account = accountRepository.save(account);
        log.info("Account created: {} for user: {}",
            account.getAccountNumber(), userId);

        // Publish event to Kafka
        eventPublisher.publishAccountCreated(account);

        return mapToResponse(account);
    }

    /**
     * Returns all accounts for the logged-in user.
     */
    public List<AccountResponse> getMyAccounts(String userId) {
        return accountRepository
                .findByUserId(UUID.fromString(userId))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Returns account details by ID.
     * Ensures the account belongs to the requesting user.
     */
    public AccountResponse getAccount(String accountId, String userId) {
        Account account = accountRepository
                .findByIdAndUserId(
                    UUID.fromString(accountId),
                    UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException(
                    "Account not found: " + accountId));
        return mapToResponse(account);
    }

    /**
     * Returns current balance for an account.
     */
    public BalanceResponse getBalance(String accountId, String userId) {
        Account account = accountRepository
                .findByIdAndUserId(
                    UUID.fromString(accountId),
                    UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException(
                    "Account not found: " + accountId));

        return BalanceResponse.builder()
                .accountId(account.getId())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .asOf(LocalDateTime.now())
                .build();
    }

    /**
     * Closes an account.
     * Balance must be zero before closing.
     */
    @Transactional
    public AccountResponse closeAccount(String accountId, String userId) {
        Account account = accountRepository
                .findByIdAndUserId(
                    UUID.fromString(accountId),
                    UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException(
                    "Account not found: " + accountId));

        if (account.getBalance().compareTo(java.math.BigDecimal.ZERO) != 0) {
            throw new RuntimeException(
                "Account balance must be zero before closing");
        }

        account.setStatus("CLOSED");
        account.setUpdatedAt(LocalDateTime.now());
        account = accountRepository.save(account);

        eventPublisher.publishAccountClosed(account);
        log.info("Account closed: {}", account.getAccountNumber());

        return mapToResponse(account);
    }

    /**
     * Generates a unique 12-digit account number.
     */
    private String generateAccountNumber() {
        String number;
        do {
            number = "FT" + String.format("%010d",
                new Random().nextLong(9_999_999_999L));
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .userId(account.getUserId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .build();
    }
    @Transactional
    public Account adjustBalance(String accountId,
            java.math.BigDecimal amount, String operation) {

        Account account = accountRepository
                .findById(UUID.fromString(accountId))
                .orElseThrow(() -> new RuntimeException(
                    "Account not found: " + accountId));

        if ("DEBIT".equals(operation)) {
            if (account.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient funds");
            }
            account.setBalance(account.getBalance().subtract(amount));
        } else if ("CREDIT".equals(operation)) {
            account.setBalance(account.getBalance().add(amount));
        }

        account.setUpdatedAt(java.time.LocalDateTime.now());
        account = accountRepository.save(account);
        eventPublisher.publishBalanceUpdated(account);
        return account;
    }
}