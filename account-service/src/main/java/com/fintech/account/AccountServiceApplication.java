package com.fintech.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Account Service — Manages all customer bank accounts.
 *
 * Responsibilities:
 *  - Create / close accounts
 *  - Balance queries
 *  - Account status management
 *  - Publish account events to Kafka
 */
@SpringBootApplication
public class AccountServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccountServiceApplication.class, args);
    }
}