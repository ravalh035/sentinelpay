package com.sentinelpay.fraud.rules;

import com.sentinelpay.config.AppProperties;
import com.sentinelpay.fraud.FraudRule;
import com.sentinelpay.fraud.RuleContext;
import com.sentinelpay.fraud.RuleResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Flags unusually large single transactions. The weight scales with how far the
 * amount exceeds the configured high-value cap (up to +40).
 */
@Component
public class AmountThresholdRule implements FraudRule {

    private static final String NAME = "AMOUNT_THRESHOLD";
    private final BigDecimal highValue;

    public AmountThresholdRule(AppProperties props) {
        this.highValue = props.fraud().amount().highValue();
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public RuleResult evaluate(RuleContext ctx) {
        if (ctx.amount().compareTo(highValue) <= 0) {
            return RuleResult.notTriggered(NAME);
        }
        // ratio of 1x over the cap -> +20, 3x or more -> +40
        double ratio = ctx.amount().divide(highValue, java.math.MathContext.DECIMAL64).doubleValue();
        int weight = Math.min(40, 20 + (int) ((ratio - 1) * 10));
        return RuleResult.triggered(NAME, weight,
                "Amount %s exceeds high-value cap %s".formatted(ctx.amount(), highValue));
    }
}
