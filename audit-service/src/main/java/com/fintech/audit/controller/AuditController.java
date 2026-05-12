package com.fintech.audit.controller;

import com.fintech.audit.dto.AuditLog;
import com.fintech.audit.service.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping("/entity/{entityId}")
    public ResponseEntity<Map<String, Object>> getByEntity(
            @PathVariable("entityId") String entityId) {
        List<AuditLog> logs =
            auditLogRepository.findByEntityIdOrderByCreatedAtDesc(
                entityId);
        return ResponseEntity.ok(Map.of("status", 200, "data", logs));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getByUser(
            @PathVariable("userId") String userId) {
        List<AuditLog> logs =
            auditLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return ResponseEntity.ok(Map.of("status", 200, "data", logs));
    }
}