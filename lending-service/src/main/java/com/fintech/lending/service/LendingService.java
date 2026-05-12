package com.fintech.lending.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.lending.dto.LoanRequest;
import com.fintech.lending.dto.LoanResponse;
import com.fintech.lending.entity.LoanApplication;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LendingService {

    private final LoanRepository loanRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    public LoanResponse applyForLoan(String userId, LoanRequest request) {
        BigDecimal emi = calculateEmi(
            request.getLoanAmount(),
            request.getTenureMonths(),
            new BigDecimal("12.00")
        );

        LoanApplication loan = LoanApplication.builder()
                .userId(UUID.fromString(userId))
                .loanAmount(request.getLoanAmount())
                .tenureMonths(request.getTenureMonths())
                .interestRate(new BigDecimal("12.00"))
                .monthlyEmi(emi)
                .purpose(request.getPurpose())
                .status("APPROVED")
                .reviewedAt(LocalDateTime.now())
                .build();

        loan = loanRepository.save(loan);
        log.info("Loan approved for user: {} amount: {}",
            userId, request.getLoanAmount());

        publishLoanEvent(loan);
        return mapToResponse(loan);
    }

    public LoanResponse getLoan(String loanId) {
        LoanApplication loan = loanRepository
                .findById(UUID.fromString(loanId))
                .orElseThrow(() -> new RuntimeException(
                    "Loan not found: " + loanId));
        return mapToResponse(loan);
    }

    public List<LoanResponse> getMyLoans(String userId) {
        return loanRepository
                .findByUserId(UUID.fromString(userId))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BigDecimal calculateEmi(BigDecimal principal,
            int months, BigDecimal annualRate) {
        BigDecimal monthlyRate = annualRate
            .divide(new BigDecimal("1200"), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal onePlusRPowN = onePlusR.pow(months,
            new MathContext(10));
        BigDecimal numerator = principal.multiply(monthlyRate)
            .multiply(onePlusRPowN);
        BigDecimal denominator = onePlusRPowN.subtract(BigDecimal.ONE);
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    private void publishLoanEvent(LoanApplication loan) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "LOAN_" + loan.getStatus());
            event.put("loanId", loan.getId().toString());
            event.put("userId", loan.getUserId().toString());
            event.put("amount", loan.getLoanAmount());
            event.put("emi", loan.getMonthlyEmi());
            event.put("timestamp", LocalDateTime.now().toString());

            kafkaTemplate.send("loan-events",
                loan.getUserId().toString(),
                objectMapper.writeValueAsString(event));
        } catch (Exception e) {
            log.error("Failed to publish loan event: {}", e.getMessage());
        }
    }

    private LoanResponse mapToResponse(LoanApplication loan) {
        return LoanResponse.builder()
                .id(loan.getId())
                .userId(loan.getUserId())
                .loanAmount(loan.getLoanAmount())
                .tenureMonths(loan.getTenureMonths())
                .interestRate(loan.getInterestRate())
                .monthlyEmi(loan.getMonthlyEmi())
                .status(loan.getStatus())
                .purpose(loan.getPurpose())
                .rejectionReason(loan.getRejectionReason())
                .appliedAt(loan.getAppliedAt())
                .reviewedAt(loan.getReviewedAt())
                .build();
    }
}