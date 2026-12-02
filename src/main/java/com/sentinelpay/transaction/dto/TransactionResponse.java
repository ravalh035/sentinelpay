package com.sentinelpay.transaction.dto;

import com.sentinelpay.fraud.FraudDecision;
import com.sentinelpay.transaction.Transaction;
import com.sentinelpay.transaction.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record TransactionResponse(
        String reference,
        String accountNumber,
        BigDecimal amount,
        String currency,
        TransactionStatus status,
        int riskScore,
        FraudDecision decision,
        List<String> triggeredRules,
        String riskReason,
        Instant occurredAt
) {
    public static TransactionResponse of(Transaction txn, FraudDecision decision, List<String> triggeredRules) {
        return new TransactionResponse(
                txn.getReference(), txn.getAccountNumber(), txn.getAmount(), txn.getCurrency(),
                txn.getStatus(), txn.getRiskScore(), decision, triggeredRules,
                txn.getRiskReason(), txn.getOccurredAt());
    }
}
