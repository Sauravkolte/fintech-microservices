package com.fintech.transaction.service;

import com.fintech.transaction.dto.TransferRequest;
import com.fintech.transaction.dto.TransactionResponse;
import com.fintech.transaction.entity.Transaction;
import com.fintech.transaction.event.TransactionEventPublisher;
import com.fintech.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * TransactionService — Orchestrates the fund transfer Saga.
 *
 * Saga steps:
 *  1. Check idempotency key — return cached result if duplicate
 *  2. Create transaction record (status: PENDING)
 *  3. Debit source account
 *  4. Credit destination account
 *  5. If credit fails — compensate by crediting source back
 *  6. Update transaction status (COMPLETED or FAILED)
 *  7. Publish event to Kafka
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionEventPublisher eventPublisher;
    private final AccountClient accountClient;
    private final RedisTemplate<String, String> redisTemplate;

    private static final String IDEMPOTENCY_PREFIX = "txn:idem:";

    @Transactional
    public TransactionResponse transfer(
            String userId, String idempotencyKey,
            TransferRequest request) {

        // Step 1 — Check idempotency
        Optional<Transaction> existing =
            transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            log.info("Duplicate request — returning cached result: {}",
                idempotencyKey);
            return mapToResponse(existing.get());
        }

        // Step 2 — Create PENDING transaction
        Transaction txn = Transaction.builder()
                .idempotencyKey(idempotencyKey)
                .sourceAccountId(request.getSourceAccountId())
                .destinationAccountId(request.getDestinationAccountId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .description(request.getDescription())
                .initiatedBy(UUID.fromString(userId))
                .status("PENDING")
                .build();

        txn = transactionRepository.save(txn);
        log.info("Transaction created: {}", txn.getId());

        // Step 3 — Debit source account
        boolean debited = accountClient.debit(
            request.getSourceAccountId(),
            UUID.fromString(userId),
            request.getAmount(),
            request.getCurrency()
        );

        if (!debited) {
            txn.setStatus("FAILED");
            txn.setFailureReason("Insufficient funds or account error");
            txn.setUpdatedAt(LocalDateTime.now());
            txn = transactionRepository.save(txn);
            eventPublisher.publishTransferFailed(txn);
            return mapToResponse(txn);
        }

        // Step 4 — Credit destination account
        boolean credited = accountClient.credit(
            request.getDestinationAccountId(),
            UUID.fromString(userId),
            request.getAmount(),
            request.getCurrency()
        );

        if (!credited) {
            // Step 5 — Compensate: credit back source account
            log.warn("Credit failed — compensating debit for txn: {}",
                txn.getId());
            accountClient.credit(
                request.getSourceAccountId(),
                UUID.fromString(userId),
                request.getAmount(),
                request.getCurrency()
            );

            txn.setStatus("FAILED");
            txn.setFailureReason("Credit to destination failed");
            txn.setUpdatedAt(LocalDateTime.now());
            txn = transactionRepository.save(txn);
            eventPublisher.publishTransferFailed(txn);
            return mapToResponse(txn);
        }

        // Step 6 — Mark COMPLETED
        txn.setStatus("COMPLETED");
        txn.setUpdatedAt(LocalDateTime.now());
        txn.setCompletedAt(LocalDateTime.now());
        txn = transactionRepository.save(txn);

        // Step 7 — Publish success event
        eventPublisher.publishTransferCompleted(txn);
        log.info("Transfer completed: {}", txn.getId());

        return mapToResponse(txn);
    }

    public TransactionResponse getTransaction(String txnId) {
        Transaction txn = transactionRepository
                .findById(UUID.fromString(txnId))
                .orElseThrow(() -> new RuntimeException(
                    "Transaction not found: " + txnId));
        return mapToResponse(txn);
    }

    public List<TransactionResponse> getMyTransactions(String userId) {
        return transactionRepository
                .findByInitiatedBy(UUID.fromString(userId))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TransactionResponse mapToResponse(Transaction txn) {
        return TransactionResponse.builder()
                .id(txn.getId())
                .idempotencyKey(txn.getIdempotencyKey())
                .sourceAccountId(txn.getSourceAccountId())
                .destinationAccountId(txn.getDestinationAccountId())
                .amount(txn.getAmount())
                .currency(txn.getCurrency())
                .status(txn.getStatus())
                .description(txn.getDescription())
                .failureReason(txn.getFailureReason())
                .createdAt(txn.getCreatedAt())
                .completedAt(txn.getCompletedAt())
                .build();
    }
}
