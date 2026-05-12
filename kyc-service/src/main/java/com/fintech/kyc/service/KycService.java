package com.fintech.kyc.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.kyc.dto.KycRequest;
import com.fintech.kyc.dto.KycResponse;
import com.fintech.kyc.entity.KycRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KycService {

    private final KycRepository kycRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    public KycResponse submitKyc(String userId, KycRequest request) {
        if (kycRepository.existsByUserId(UUID.fromString(userId))) {
            throw new RuntimeException(
                "KYC already submitted for user: " + userId);
        }

        KycRecord record = KycRecord.builder()
                .userId(UUID.fromString(userId))
                .fullName(request.getFullName())
                .dateOfBirth(request.getDateOfBirth())
                .documentType(request.getDocumentType())
                .documentNumber(request.getDocumentNumber())
                .status("PENDING")
                .build();

        record = kycRepository.save(record);
        log.info("KYC submitted for user: {}", userId);

        // Auto-approve for dev (in production this would be manual/Onfido)
        record = autoApprove(record);

        publishKycEvent(record);
        return mapToResponse(record);
    }

    public KycResponse getKycStatus(String userId) {
        KycRecord record = kycRepository
                .findByUserId(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException(
                    "KYC not found for user: " + userId));
        return mapToResponse(record);
    }

    @Transactional
    private KycRecord autoApprove(KycRecord record) {
        record.setStatus("APPROVED");
        record.setReviewedAt(LocalDateTime.now());
        return kycRepository.save(record);
    }

    private void publishKycEvent(KycRecord record) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "KYC_" + record.getStatus());
            event.put("userId", record.getUserId().toString());
            event.put("kycId", record.getId().toString());
            event.put("status", record.getStatus());
            event.put("timestamp", LocalDateTime.now().toString());

            kafkaTemplate.send("kyc-events",
                record.getUserId().toString(),
                objectMapper.writeValueAsString(event));

        } catch (Exception e) {
            log.error("Failed to publish KYC event: {}", e.getMessage());
        }
    }

    private KycResponse mapToResponse(KycRecord record) {
        return KycResponse.builder()
                .id(record.getId())
                .userId(record.getUserId())
                .fullName(record.getFullName())
                .documentType(record.getDocumentType())
                .documentNumber(record.getDocumentNumber())
                .status(record.getStatus())
                .rejectionReason(record.getRejectionReason())
                .submittedAt(record.getSubmittedAt())
                .reviewedAt(record.getReviewedAt())
                .build();
    }
}