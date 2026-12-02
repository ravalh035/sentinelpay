package com.sentinelpay.transaction;

import com.sentinelpay.account.Account;
import com.sentinelpay.account.AccountService;
import com.sentinelpay.config.AppProperties;
import com.sentinelpay.exception.ResourceNotFoundException;
import com.sentinelpay.fraud.FraudAlertService;
import com.sentinelpay.fraud.FraudDecision;
import com.sentinelpay.fraud.FraudEngine;
import com.sentinelpay.fraud.FraudEvaluation;
import com.sentinelpay.fraud.MerchantBlacklist;
import com.sentinelpay.fraud.RuleContext;
import com.sentinelpay.fraud.RuleResult;
import com.sentinelpay.transaction.dto.TransactionRequest;
import com.sentinelpay.transaction.dto.TransactionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/**
 * Orchestrates the transaction flow:
 *   1. load the account,
 *   2. assemble a {@link RuleContext} (including the velocity count),
 *   3. run the {@link FraudEngine},
 *   4. persist the transaction with its decision,
 *   5. for REVIEW/DECLINE, raise a fraud alert; for APPROVE, post the balance.
 *
 * Steps 3–5 run in one transaction so a transaction and its alert are always consistent.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final FraudEngine fraudEngine;
    private final FraudAlertService fraudAlertService;
    private final MerchantBlacklist merchantBlacklist;
    private final AppProperties props;

    @Transactional
    public TransactionResponse process(TransactionRequest request) {
        Account account = accountService.require(request.accountNumber());

        Instant now = Instant.now();
        Instant windowStart = now.minus(props.fraud().velocity().windowMinutes(), ChronoUnit.MINUTES);
        int recentCount = (int) transactionRepository.countRecent(account.getAccountNumber(), windowStart);

        RuleContext context = new RuleContext(
                account,
                request.amount(),
                request.originCountry(),
                request.merchantId(),
                request.merchantCategory(),
                now,
                recentCount,
                merchantBlacklist.contains(request.merchantId()));

        FraudEvaluation evaluation = fraudEngine.evaluate(context);
        TransactionStatus status = toStatus(evaluation.decision());

        Transaction txn = Transaction.builder()
                .reference("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                .accountNumber(account.getAccountNumber())
                .amount(request.amount())
                .currency(account.getCurrency())
                .originCountry(request.originCountry())
                .merchantId(request.merchantId())
                .merchantCategory(request.merchantCategory())
                .occurredAt(now)
                .status(status)
                .riskScore(evaluation.score())
                .riskReason(evaluation.reasonSummary())
                .build();
        transactionRepository.save(txn);

        if (evaluation.decision() == FraudDecision.APPROVE) {
            postBalance(account, request.amount(), now);
        } else {
            fraudAlertService.raise(txn.getReference(), account.getAccountNumber(), evaluation);
            log.info("Fraud alert raised for {} (score={}, decision={})",
                    txn.getReference(), evaluation.score(), evaluation.decision());
        }

        List<String> triggered = evaluation.triggered().stream().map(RuleResult::ruleName).toList();
        return TransactionResponse.of(txn, evaluation.decision(), triggered);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> history(String accountNumber) {
        // Ensure the account exists so callers get 404, not an empty list, for a bad number.
        accountService.require(accountNumber);
        return transactionRepository.findByAccountNumberOrderByOccurredAtDesc(accountNumber).stream()
                .map(t -> TransactionResponse.of(t, FraudDecision.valueOf(decisionName(t)), List.of()))
                .toList();
    }

    @Transactional(readOnly = true)
    public TransactionResponse get(String reference) {
        Transaction txn = transactionRepository.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", reference));
        return TransactionResponse.of(txn, FraudDecision.valueOf(decisionName(txn)), List.of());
    }

    private void postBalance(Account account, java.math.BigDecimal amount, Instant now) {
        account.setBalance(account.getBalance().subtract(amount));
        account.setLastActivityAt(now);
    }

    private TransactionStatus toStatus(FraudDecision decision) {
        return switch (decision) {
            case APPROVE -> TransactionStatus.APPROVED;
            case REVIEW -> TransactionStatus.PENDING_REVIEW;
            case DECLINE -> TransactionStatus.DECLINED;
        };
    }

    private String decisionName(Transaction txn) {
        return switch (txn.getStatus()) {
            case APPROVED -> FraudDecision.APPROVE.name();
            case PENDING_REVIEW -> FraudDecision.REVIEW.name();
            case DECLINED -> FraudDecision.DECLINE.name();
        };
    }
}
