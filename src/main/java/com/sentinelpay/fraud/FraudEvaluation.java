package com.sentinelpay.fraud;

import java.util.List;

/**
 * Aggregated result of running every rule against a transaction.
 *
 * @param score     total risk score, capped at 100
 * @param decision  APPROVE / REVIEW / DECLINE derived from configured thresholds
 * @param triggered the rules that fired, with their weights and reasons
 */
public record FraudEvaluation(int score, FraudDecision decision, List<RuleResult> triggered) {

    public String reasonSummary() {
        if (triggered.isEmpty()) {
            return "No rules triggered";
        }
        return triggered.stream()
                .map(r -> "%s (+%d): %s".formatted(r.ruleName(), r.weight(), r.reason()))
                .reduce((a, b) -> a + "; " + b)
                .orElse("");
    }
}
