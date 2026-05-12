package com.fintech.notification.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Consumes events from Kafka and sends notifications.
 * Listens to: txn-events, account-events
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionEventConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "txn-events",
                   groupId = "notification-service")
    public void handleTransactionEvent(String message) {
        try {
            Map<String, Object> event =
                objectMapper.readValue(message, Map.class);

            String eventType = (String) event.get("eventType");
            String txnId = (String) event.get("transactionId");
            Object amount = event.get("amount");

            log.info("📧 Notification triggered: {} | txn: {} | amount: {}",
                eventType, txnId, amount);

            if ("TRANSFER_COMPLETED".equals(eventType)) {
                sendTransferSuccessNotification(event);
            } else if ("TRANSFER_FAILED".equals(eventType)) {
                sendTransferFailedNotification(event);
            }

        } catch (Exception e) {
            log.error("Failed to process txn event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "account-events",
                   groupId = "notification-service")
    public void handleAccountEvent(String message) {
        try {
            Map<String, Object> event =
                objectMapper.readValue(message, Map.class);

            String eventType = (String) event.get("eventType");
            log.info("📧 Account notification: {}", eventType);

            if ("ACCOUNT_CREATED".equals(eventType)) {
                log.info("✅ Welcome notification sent for account: {}",
                    event.get("accountNumber"));
            }

        } catch (Exception e) {
            log.error("Failed to process account event: {}",
                e.getMessage());
        }
    }

    private void sendTransferSuccessNotification(
            Map<String, Object> event) {
        log.info("✅ SMS/Email sent: Transfer of {} {} completed. " +
                 "Txn ID: {}",
            event.get("amount"),
            event.get("currency"),
            event.get("transactionId"));
    }

    private void sendTransferFailedNotification(
            Map<String, Object> event) {
        log.warn("❌ SMS/Email sent: Transfer of {} {} FAILED. " +
                 "Txn ID: {}",
            event.get("amount"),
            event.get("currency"),
            event.get("transactionId"));
    }
}