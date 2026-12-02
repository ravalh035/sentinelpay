package com.sentinelpay.account.dto;

import com.sentinelpay.account.Account;
import com.sentinelpay.account.AccountStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountDto(
        String accountNumber,
        String holderName,
        String homeCountry,
        String currency,
        BigDecimal balance,
        AccountStatus status,
        Instant lastActivityAt
) {
    public static AccountDto from(Account a) {
        return new AccountDto(a.getAccountNumber(), a.getHolderName(), a.getHomeCountry(),
                a.getCurrency(), a.getBalance(), a.getStatus(), a.getLastActivityAt());
    }
}
