package com.fintech.lending.controller;

import com.fintech.lending.dto.LoanRequest;
import com.fintech.lending.dto.LoanResponse;
import com.fintech.lending.service.LendingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/loans")
@RequiredArgsConstructor
public class LendingController {

    private final LendingService lendingService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> applyForLoan(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody @Valid LoanRequest request) {

        LoanResponse response = lendingService.applyForLoan(
            userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of("status", 201, "data", response,
                   "message", "Loan application submitted"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getLoan(
            @PathVariable("id") String id,
            @RequestHeader("X-User-Id") String userId) {

        LoanResponse response = lendingService.getLoan(id);
        return ResponseEntity.ok(
            Map.of("status", 200, "data", response,
                   "message", "Loan retrieved"));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getMyLoans(
            @RequestHeader("X-User-Id") String userId) {

        List<LoanResponse> loans = lendingService.getMyLoans(userId);
        return ResponseEntity.ok(
            Map.of("status", 200, "data", loans,
                   "message", "Loans retrieved"));
    }
}