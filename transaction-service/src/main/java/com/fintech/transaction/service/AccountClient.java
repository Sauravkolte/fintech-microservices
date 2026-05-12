package com.fintech.transaction.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * AccountClient — HTTP client to call Account Service.
 *
 * Used by the Saga to debit and credit accounts.
 * Calls Account Service directly (internal service-to-service).
 */
@Slf4j
@Component
public class AccountClient {

    private final RestTemplate restTemplate;
    private final String accountServiceUrl;

    public AccountClient(
            @Value("${services.account-service.url:" +
                   "http://localhost:8082}") String url) {
        this.restTemplate = new RestTemplate();
        this.accountServiceUrl = url;
    }

    /**
     * Debits amount from source account.
     * Returns true if successful.
     */
    public boolean debit(UUID accountId, UUID userId,
                         BigDecimal amount, String currency) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-User-Id", userId.toString());
            headers.set("X-Internal-Service", "transaction-service");

            Map<String, Object> body = Map.of(
                "amount", amount,
                "currency", currency,
                "operation", "DEBIT"
            );

            HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                accountServiceUrl + "/v1/accounts/"
                    + accountId + "/balance/adjust",
                HttpMethod.POST, request, Map.class);

            return response.getStatusCode().is2xxSuccessful();

        } catch (Exception e) {
            log.error("Debit failed for account {}: {}",
                accountId, e.getMessage());
            return false;
        }
    }

    /**
     * Credits amount to destination account.
     * Returns true if successful.
     */
    public boolean credit(UUID accountId, UUID userId,
                          BigDecimal amount, String currency) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-User-Id", userId.toString());
            headers.set("X-Internal-Service", "transaction-service");

            Map<String, Object> body = Map.of(
                "amount", amount,
                "currency", currency,
                "operation", "CREDIT"
            );

            HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                accountServiceUrl + "/v1/accounts/"
                    + accountId + "/balance/adjust",
                HttpMethod.POST, request, Map.class);

            return response.getStatusCode().is2xxSuccessful();

        } catch (Exception e) {
            log.error("Credit failed for account {}: {}",
                accountId, e.getMessage());
            return false;
        }
    }
}