package com.sentinelpay.account;

import com.sentinelpay.account.dto.AccountDto;
import com.sentinelpay.account.dto.CreateAccountRequest;
import com.sentinelpay.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public AccountDto create(CreateAccountRequest request) {
        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .holderName(request.holderName())
                .homeCountry(request.homeCountry())
                .currency(request.currency())
                .balance(request.openingBalance())
                .status(AccountStatus.ACTIVE)
                .build();
        return AccountDto.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountDto get(String accountNumber) {
        return AccountDto.from(require(accountNumber));
    }

    @Transactional(readOnly = true)
    public List<AccountDto> list() {
        return accountRepository.findAll().stream().map(AccountDto::from).toList();
    }

    /** Returns the managed entity (not a DTO) for callers that mutate it, e.g. the transaction flow. */
    public Account require(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account", accountNumber));
    }

    private String generateAccountNumber() {
        String candidate;
        do {
            candidate = "ACCT" + ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L);
        } while (accountRepository.existsByAccountNumber(candidate));
        return candidate;
    }
}
