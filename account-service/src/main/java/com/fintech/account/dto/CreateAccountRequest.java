package com.fintech.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * CreateAccountRequest — Input for POST /v1/accounts
 */
@Data
public class CreateAccountRequest {

    @NotBlank(message = "Account type is required")
    private String accountType; // SAVINGS, CURRENT, FIXED

    private String currency = "INR";

    @Positive(message = "Initial deposit must be positive")
    private BigDecimal initialDeposit = BigDecimal.ZERO;
}
