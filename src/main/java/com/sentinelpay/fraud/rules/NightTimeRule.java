package com.sentinelpay.fraud.rules;

import com.sentinelpay.fraud.FraudRule;
import com.sentinelpay.fraud.RuleContext;
import com.sentinelpay.fraud.RuleResult;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;

/**
 * Mild signal: transactions in the small hours (00:00–05:00 UTC) are slightly
 * more likely to be fraudulent. Low weight on its own; meaningful in combination.
 */
@Component
public class NightTimeRule implements FraudRule {

    private static final String NAME = "NIGHT_TIME";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public RuleResult evaluate(RuleContext ctx) {
        int hour = ctx.timestamp().atZone(ZoneOffset.UTC).getHour();
        if (hour >= 5) {
            return RuleResult.notTriggered(NAME);
        }
        return RuleResult.triggered(NAME, 10, "Transaction at %02d:00 UTC (off-hours)".formatted(hour));
    }
}
