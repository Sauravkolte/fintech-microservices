package com.fintech.transaction.controller;

import com.fintech.transaction.dto.TransactionResponse;
import com.fintech.transaction.dto.TransferRequest;
import com.fintech.transaction.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * TransactionController — REST endpoints for fund transfers.
 *
 * POST /v1/transactions          — initiate transfer
 * GET  /v1/transactions/{id}     — get transaction
 * GET  /v1/transactions          — my transaction history
 *
 * IMPORTANT: Every POST requires Idempotency-Key header.
 */
@Slf4j
@RestController
@RequestMapping("/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> transfer(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody @Valid TransferRequest request) {

        log.debug("Transfer request from user: {} key: {}",
            userId, idempotencyKey);

        TransactionResponse response = transactionService.transfer(
            userId, idempotencyKey, request);

        int status = "COMPLETED".equals(response.getStatus())
            ? 201 : 200;

        return ResponseEntity.status(status).body(
            Map.of("status", status,
                   "data", response,
                   "message", "Transfer " + response.getStatus()
                       .toLowerCase()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTransaction(
            @PathVariable String id,
            @RequestHeader("X-User-Id") String userId) {

        TransactionResponse response =
            transactionService.getTransaction(id);

        return ResponseEntity.ok(
            Map.of("status", 200,
                   "data", response,
                   "message", "Transaction retrieved"));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getMyTransactions(
            @RequestHeader("X-User-Id") String userId) {

        List<TransactionResponse> transactions =
            transactionService.getMyTransactions(userId);

        return ResponseEntity.ok(
            Map.of("status", 200,
                   "data", transactions,
                   "message", "Transactions retrieved"));
    }
}