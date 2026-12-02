package com.sentinelpay.fraud.rules;

import com.sentinelpay.fraud.FraudTestFixtures;
import com.sentinelpay.fraud.RuleContext;
import com.sentinelpay.fraud.RuleResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class AmountThresholdRuleTest {

    private final AmountThresholdRule rule = new AmountThresholdRule(FraudTestFixtures.props());

    @Test
    void doesNotTriggerBelowCap() {
        RuleContext ctx = FraudTestFixtures.context(new BigDecimal("1000.00"), "IN", "M1", 0, false);
        assertThat(rule.evaluate(ctx).triggered()).isFalse();
    }

    @Test
    void triggersAboveCapWithScaledWeight() {
        RuleContext ctx = FraudTestFixtures.context(new BigDecimal("300000.00"), "IN", "M1", 0, false);
        RuleResult result = rule.evaluate(ctx);
        assertThat(result.triggered()).isTrue();
        assertThat(result.weight()).isBetween(20, 40);
    }

    @Test
    void weightIsCappedAt40ForExtremeAmounts() {
        RuleContext ctx = FraudTestFixtures.context(new BigDecimal("5000000.00"), "IN", "M1", 0, false);
        assertThat(rule.evaluate(ctx).weight()).isEqualTo(40);
    }
}
