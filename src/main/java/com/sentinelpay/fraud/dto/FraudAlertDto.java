package com.sentinelpay.fraud.dto;

import com.sentinelpay.fraud.AlertStatus;
import com.sentinelpay.fraud.FraudAlert;
import com.sentinelpay.fraud.FraudDecision;

import java.time.Instant;

public record FraudAlertDto(
        Long id,
        String transactionReference,
        String accountNumber,
        int riskScore,
        FraudDecision decision,
        String reasons,
        AlertStatus status,
        String reviewedBy,
        String reviewNote,
        Instant createdAt
) {
    public static FraudAlertDto from(FraudAlert a) {
        return new FraudAlertDto(a.getId(), a.getTransactionReference(), a.getAccountNumber(),
                a.getRiskScore(), a.getDecision(), a.getReasons(), a.getStatus(),
                a.getReviewedBy(), a.getReviewNote(), a.getCreatedAt());
    }
}
