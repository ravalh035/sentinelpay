package com.sentinelpay.fraud.rules;

import com.sentinelpay.account.Account;
import com.sentinelpay.account.AccountStatus;
import com.sentinelpay.fraud.FraudRule;
import com.sentinelpay.fraud.RuleContext;
import com.sentinelpay.fraud.RuleResult;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Flags sudden activity on an account that has been dormant for a long time —
 * a common pattern when a long-idle account is taken over.
 */
@Component
public class DormantAccountRule implements FraudRule {

    private static final String NAME = "DORMANT_ACCOUNT";
    private static final long DORMANT_DAYS = 90;

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public RuleResult evaluate(RuleContext ctx) {
        Account account = ctx.account();
        if (account.getStatus() == AccountStatus.DORMANT) {
            return RuleResult.triggered(NAME, 30, "Account is flagged DORMANT");
        }
        Instant last = account.getLastActivityAt();
        if (last != null && Duration.between(last, ctx.timestamp()).toDays() >= DORMANT_DAYS) {
            return RuleResult.triggered(NAME, 20,
                    "No activity for %d+ days before this transaction".formatted(DORMANT_DAYS));
        }
        return RuleResult.notTriggered(NAME);
    }
}
