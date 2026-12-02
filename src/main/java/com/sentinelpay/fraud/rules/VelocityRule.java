package com.sentinelpay.fraud.rules;

import com.sentinelpay.config.AppProperties;
import com.sentinelpay.fraud.FraudRule;
import com.sentinelpay.fraud.RuleContext;
import com.sentinelpay.fraud.RuleResult;
import org.springframework.stereotype.Component;

/**
 * Flags "card testing" / rapid-fire behaviour: many transactions on one account
 * within a short window. The context carries the pre-computed recent count.
 */
@Component
public class VelocityRule implements FraudRule {

    private static final String NAME = "VELOCITY";
    private final int maxTransactions;
    private final int windowMinutes;

    public VelocityRule(AppProperties props) {
        this.maxTransactions = props.fraud().velocity().maxTransactions();
        this.windowMinutes = props.fraud().velocity().windowMinutes();
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public RuleResult evaluate(RuleContext ctx) {
        if (ctx.recentTransactionCount() <= maxTransactions) {
            return RuleResult.notTriggered(NAME);
        }
        int over = ctx.recentTransactionCount() - maxTransactions;
        int weight = Math.min(45, 15 + over * 10);
        return RuleResult.triggered(NAME, weight,
                "%d transactions in the last %d min (limit %d)"
                        .formatted(ctx.recentTransactionCount(), windowMinutes, maxTransactions));
    }
}
