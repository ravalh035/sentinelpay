package com.sentinelpay.fraud.rules;

import com.sentinelpay.fraud.FraudRule;
import com.sentinelpay.fraud.RuleContext;
import com.sentinelpay.fraud.RuleResult;
import org.springframework.stereotype.Component;

/**
 * Flags a transaction originating from a country other than the account's home
 * country — a classic indicator of a compromised card used abroad.
 */
@Component
public class CountryMismatchRule implements FraudRule {

    private static final String NAME = "COUNTRY_MISMATCH";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public RuleResult evaluate(RuleContext ctx) {
        String home = ctx.account().getHomeCountry();
        String origin = ctx.originCountry();
        if (origin == null || origin.equalsIgnoreCase(home)) {
            return RuleResult.notTriggered(NAME);
        }
        return RuleResult.triggered(NAME, 25,
                "Origin country %s differs from account home %s".formatted(origin, home));
    }
}
