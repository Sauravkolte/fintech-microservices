package com.fintech.kyc.controller;

import com.fintech.kyc.dto.KycRequest;
import com.fintech.kyc.dto.KycResponse;
import com.fintech.kyc.service.KycService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/kyc")
@RequiredArgsConstructor
public class KycController {

    private final KycService kycService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> submitKyc(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody @Valid KycRequest request) {

        KycResponse response = kycService.submitKyc(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of("status", 201, "data", response,
                   "message", "KYC submitted successfully"));
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getKycStatus(
            @RequestHeader("X-User-Id") String userId) {

        KycResponse response = kycService.getKycStatus(userId);
        return ResponseEntity.ok(
            Map.of("status", 200, "data", response,
                   "message", "KYC status retrieved"));
    }
}