package com.sentinelpay.fraud;

import com.sentinelpay.fraud.rules.AmountThresholdRule;
import com.sentinelpay.fraud.rules.BlacklistedMerchantRule;
import com.sentinelpay.fraud.rules.CountryMismatchRule;
import com.sentinelpay.fraud.rules.DormantAccountRule;
import com.sentinelpay.fraud.rules.NightTimeRule;
import com.sentinelpay.fraud.rules.VelocityRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FraudEngineTest {

    private FraudEngine engine;

    @BeforeEach
    void setUp() {
        var props = FraudTestFixtures.props();
        List<FraudRule> rules = List.of(
                new AmountThresholdRule(props),
                new VelocityRule(props),
                new CountryMismatchRule(),
                new NightTimeRule(),
                new BlacklistedMerchantRule(),
                new DormantAccountRule());
        engine = new FraudEngine(rules, props);
    }

    @Test
    void cleanDomesticTransactionIsApproved() {
        var ctx = FraudTestFixtures.context(new BigDecimal("500.00"), "IN", "M-OK", 1, false);
        FraudEvaluation result = engine.evaluate(ctx);
        assertThat(result.decision()).isEqualTo(FraudDecision.APPROVE);
        assertThat(result.score()).isZero();
    }

    @Test
    void foreignHighValueTransactionIsReviewed() {
        // country mismatch (+25) + amount well over cap (+30) -> REVIEW band
        var ctx = FraudTestFixtures.context(new BigDecimal("300000.00"), "RU", "M-OK", 1, false);
        FraudEvaluation result = engine.evaluate(ctx);
        assertThat(result.decision()).isEqualTo(FraudDecision.REVIEW);
        assertThat(result.triggered()).extracting(RuleResult::ruleName)
                .contains("COUNTRY_MISMATCH", "AMOUNT_THRESHOLD");
    }

    @Test
    void blacklistedMerchantAbroadIsDeclined() {
        // blacklist (+60) + country mismatch (+25) -> >= decline threshold (80)
        var ctx = FraudTestFixtures.context(new BigDecimal("1000.00"), "RU", "MERCH-DARKBAZAAR", 1, true);
        FraudEvaluation result = engine.evaluate(ctx);
        assertThat(result.decision()).isEqualTo(FraudDecision.DECLINE);
        assertThat(result.score()).isGreaterThanOrEqualTo(80);
    }

    @Test
    void scoreIsCappedAt100() {
        var ctx = FraudTestFixtures.context(new BigDecimal("9000000.00"), "RU", "MERCH-DARKBAZAAR", 20, true);
        assertThat(engine.evaluate(ctx).score()).isLessThanOrEqualTo(100);
    }
}
