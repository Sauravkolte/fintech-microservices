package com.fintech.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Auth / IAM Service — Entry point.
 *
 * Responsibilities:
 *  - User registration
 *  - Login and JWT token issuance
 *  - Token refresh
 *  - Logout (token blacklisting)
 */
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}