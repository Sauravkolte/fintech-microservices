package com.fintech.account.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.account.entity.Account;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * AccountEventPublisher — Publishes account events to Kafka.
 *
 * Events published:
 *  - ACCOUNT_CREATED — when new account is opened
 *  - ACCOUNT_CLOSED  — when account is closed
 *  - BALANCE_UPDATED — when balance changes
 *
 * Consumed by: Notification Service, Audit Service
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AccountEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private static final String TOPIC = "account-events";

    public void publishAccountCreated(Account account) {
        publishEvent("ACCOUNT_CREATED", account);
    }

    public void publishAccountClosed(Account account) {
        publishEvent("ACCOUNT_CLOSED", account);
    }

    public void publishBalanceUpdated(Account account) {
        publishEvent("BALANCE_UPDATED", account);
    }

    private void publishEvent(String eventType, Account account) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("accountId", account.getId().toString());
            event.put("userId", account.getUserId().toString());
            event.put("accountNumber", account.getAccountNumber());
            event.put("balance", account.getBalance());
            event.put("currency", account.getCurrency());
            event.put("status", account.getStatus());
            event.put("timestamp", LocalDateTime.now().toString());

            String eventJson = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(TOPIC, account.getId().toString(), eventJson);
            log.info("Published {} event for account: {}",
                eventType, account.getAccountNumber());

        } catch (Exception e) {
            log.error("Failed to publish {} event: {}", eventType, e.getMessage());
        }
    }
}