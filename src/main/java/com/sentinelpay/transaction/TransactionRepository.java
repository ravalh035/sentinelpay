package com.sentinelpay.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountNumberOrderByOccurredAtDesc(String accountNumber);

    Optional<Transaction> findByReference(String reference);

    /** Velocity support: how many transactions this account has had since {@code since}. */
    @Query("select count(t) from Transaction t where t.accountNumber = :accountNumber and t.occurredAt >= :since")
    long countRecent(@Param("accountNumber") String accountNumber, @Param("since") Instant since);
}
