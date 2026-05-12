package com.fintech.audit.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.audit.dto.AuditLog;
import com.fintech.audit.service.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuditEventConsumer {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "txn-events", groupId = "audit-service")
    public void handleTransactionEvent(String message) {
        saveAuditLog(message, "txn-events");
    }

    @KafkaListener(topics = "account-events", groupId = "audit-service")
    public void handleAccountEvent(String message) {
        saveAuditLog(message, "account-events");
    }

    private void saveAuditLog(String message, String topic) {
        try {
            Map<String, Object> event =
                objectMapper.readValue(message, Map.class);

            String eventType = (String) event.getOrDefault(
                "eventType", topic);
            String entityId = (String) event.getOrDefault(
                "transactionId",
                event.getOrDefault("accountId", "unknown").toString());
            String userId = event.getOrDefault(
                "userId", "system").toString();

            AuditLog log = AuditLog.builder()
                    .eventType(eventType)
                    .entityId(entityId)
                    .userId(userId)
                    .payload(message)
                    .build();

            auditLogRepository.save(log);
            log().info("Audit log saved: {} | entity: {}",
                eventType, entityId);

        } catch (Exception e) {
            log().error("Failed to save audit log: {}", e.getMessage());
        }
    }

    private org.slf4j.Logger log() {
        return log;
    }
}