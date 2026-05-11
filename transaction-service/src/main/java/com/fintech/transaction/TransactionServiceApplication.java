package com.fintech.transaction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Transaction Service — Handles all fund transfers.
 *
 * Responsibilities:
 *  - Fund transfers between accounts (Saga pattern)
 *  - Idempotency key validation (prevents double charges)
 *  - Transaction history
 *  - Publish events to Kafka txn-events topic
 */
@SpringBootApplication
public class TransactionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            TransactionServiceApplication.class, args);
    }
}
