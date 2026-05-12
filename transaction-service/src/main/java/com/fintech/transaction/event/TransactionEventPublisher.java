package com.fintech.transaction.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.transaction.entity.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Publishes transaction events to Kafka txn-events topic.
 * Consumed by: Notification Service, Audit Service, Fraud Service
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private static final String TOPIC = "txn-events";

    public void publishTransferCompleted(Transaction txn) {
        publishEvent("TRANSFER_COMPLETED", txn);
    }

    public void publishTransferFailed(Transaction txn) {
        publishEvent("TRANSFER_FAILED", txn);
    }

    private void publishEvent(String eventType, Transaction txn) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("transactionId", txn.getId().toString());
            event.put("idempotencyKey", txn.getIdempotencyKey());
            event.put("sourceAccountId",
                txn.getSourceAccountId().toString());
            event.put("destinationAccountId",
                txn.getDestinationAccountId().toString());
            event.put("amount", txn.getAmount());
            event.put("currency", txn.getCurrency());
            event.put("status", txn.getStatus());
            event.put("description", txn.getDescription());
            event.put("timestamp", LocalDateTime.now().toString());

            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC,
                txn.getId().toString(), json);

            log.info("Published {} for transaction: {}",
                eventType, txn.getId());

        } catch (Exception e) {
            log.error("Failed to publish event: {}", e.getMessage());
        }
    }
}