package com.sentinelpay.fraud.rules;

import com.sentinelpay.fraud.FraudRule;
import com.sentinelpay.fraud.RuleContext;
import com.sentinelpay.fraud.RuleResult;
import org.springframework.stereotype.Component;

/**
 * Strong signal: the merchant is on the blocklist. Enough on its own to push a
 * transaction into REVIEW, and into DECLINE when combined with anything else.
 */
@Component
public class BlacklistedMerchantRule implements FraudRule {

    private static final String NAME = "BLACKLISTED_MERCHANT";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public RuleResult evaluate(RuleContext ctx) {
        if (!ctx.merchantBlacklisted()) {
            return RuleResult.notTriggered(NAME);
        }
        return RuleResult.triggered(NAME, 60, "Merchant %s is blacklisted".formatted(ctx.merchantId()));
    }
}
