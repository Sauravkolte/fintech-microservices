package com.fintech.account.controller;

import com.fintech.account.dto.AccountResponse;
import com.fintech.account.dto.BalanceResponse;
import com.fintech.account.dto.CreateAccountRequest;
import com.fintech.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AccountController — REST endpoints for account management.
 *
 * IMPORTANT: userId is ALWAYS read from X-User-Id header.
 * This header is injected by the API Gateway after JWT validation.
 * Never accept userId in the request body — security risk.
 *
 * GET  /v1/accounts              — list my accounts
 * POST /v1/accounts              — create account
 * GET  /v1/accounts/{id}         — get account details
 * GET  /v1/accounts/{id}/balance — get balance
 * DELETE /v1/accounts/{id}       — close account
 */
@Slf4j
@RestController
@RequestMapping("/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createAccount(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody @Valid CreateAccountRequest request) {

        log.debug("Creating account for user: {}", userId);
        AccountResponse response = accountService.createAccount(
            userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of("status", 201,
                   "data", response,
                   "message", "Account created successfully"));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getMyAccounts(
            @RequestHeader("X-User-Id") String userId) {

        List<AccountResponse> accounts =
            accountService.getMyAccounts(userId);

        return ResponseEntity.ok(
            Map.of("status", 200,
                   "data", accounts,
                   "message", "Accounts retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getAccount(
            @PathVariable String id,
            @RequestHeader("X-User-Id") String userId) {

        AccountResponse account = accountService.getAccount(id, userId);

        return ResponseEntity.ok(
            Map.of("status", 200,
                   "data", account,
                   "message", "Account retrieved successfully"));
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<Map<String, Object>> getBalance(
            @PathVariable String id,
            @RequestHeader("X-User-Id") String userId) {

        BalanceResponse balance = accountService.getBalance(id, userId);

        return ResponseEntity.ok(
            Map.of("status", 200,
                   "data", balance,
                   "message", "Balance retrieved successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> closeAccount(
            @PathVariable String id,
            @RequestHeader("X-User-Id") String userId) {

        AccountResponse account = accountService.closeAccount(id, userId);

        return ResponseEntity.ok(
            Map.of("status", 200,
                   "data", account,
                   "message", "Account closed successfully"));
    }
}