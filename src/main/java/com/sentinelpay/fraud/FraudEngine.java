package com.sentinelpay.fraud;

import com.sentinelpay.config.AppProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs every {@link FraudRule} against a transaction, sums the triggered
 * weights into a 0–100 risk score, and maps that score to a decision using the
 * configured review/decline thresholds.
 *
 * Rules are injected as a list, so Spring supplies every rule bean on the
 * classpath — adding a rule requires no change here.
 */
@Slf4j
@Component
public class FraudEngine {

    private final List<FraudRule> rules;
    private final int reviewThreshold;
    private final int declineThreshold;

    public FraudEngine(List<FraudRule> rules, AppProperties props) {
        this.rules = rules;
        this.reviewThreshold = props.fraud().reviewThreshold();
        this.declineThreshold = props.fraud().declineThreshold();
        log.info("FraudEngine initialised with {} rules: {}", rules.size(),
                rules.stream().map(FraudRule::name).toList());
    }

    public FraudEvaluation evaluate(RuleContext context) {
        List<RuleResult> triggered = new ArrayList<>();
        int rawScore = 0;
        for (FraudRule rule : rules) {
            RuleResult result = rule.evaluate(context);
            if (result.triggered()) {
                triggered.add(result);
                rawScore += result.weight();
            }
        }
        int score = Math.min(rawScore, 100);
        FraudDecision decision = decide(score);
        return new FraudEvaluation(score, decision, triggered);
    }

    private FraudDecision decide(int score) {
        if (score >= declineThreshold) return FraudDecision.DECLINE;
        if (score >= reviewThreshold) return FraudDecision.REVIEW;
        return FraudDecision.APPROVE;
    }
}
