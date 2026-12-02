package com.sentinelpay.fraud;

import com.sentinelpay.account.Account;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Everything a {@link FraudRule} needs to score a single transaction, assembled
 * by the engine before evaluation. Rules are pure functions of this context,
 * which keeps them trivially unit-testable.
 *
 * @param account                 the account the transaction debits
 * @param amount                  transaction amount (positive, account currency)
 * @param originCountry           ISO alpha-2 country the transaction originates from
 * @param merchantId              merchant identifier
 * @param merchantCategory        merchant category (e.g. "gambling", "grocery")
 * @param timestamp               when the transaction occurred
 * @param recentTransactionCount  count of this account's transactions inside the velocity window
 * @param merchantBlacklisted     whether the merchant is on the blocklist
 */
public record RuleContext(
        Account account,
        BigDecimal amount,
        String originCountry,
        String merchantId,
        String merchantCategory,
        Instant timestamp,
        int recentTransactionCount,
        boolean merchantBlacklisted
) {}
