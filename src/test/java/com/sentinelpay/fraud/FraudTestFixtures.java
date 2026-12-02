package com.sentinelpay.fraud;

import com.sentinelpay.account.Account;
import com.sentinelpay.account.AccountStatus;
import com.sentinelpay.config.AppProperties;

import java.math.BigDecimal;
import java.time.Instant;

/** Shared builders for fraud unit tests. */
public final class FraudTestFixtures {

    private FraudTestFixtures() {}

    public static AppProperties props() {
        return new AppProperties(
                new AppProperties.Security(new AppProperties.Security.Jwt("secret", 60)),
                new AppProperties.Fraud(50, 80,
                        new AppProperties.Fraud.Velocity(10, 5),
                        new AppProperties.Fraud.Amount(new BigDecimal("150000.00"))));
    }

    public static Account account() {
        return Account.builder()
                .accountNumber("ACCT-TEST")
                .holderName("Test Holder")
                .homeCountry("IN")
                .currency("INR")
                .balance(new BigDecimal("100000.00"))
                .status(AccountStatus.ACTIVE)
                .lastActivityAt(Instant.now())
                .build();
    }

    public static RuleContext context(BigDecimal amount, String country, String merchant,
                                      int recentCount, boolean blacklisted) {
        return new RuleContext(account(), amount, country, merchant, "grocery",
                Instant.parse("2026-06-01T12:00:00Z"), recentCount, blacklisted);
    }
}
