package com.sentinelpay.transaction;

/** Lifecycle of a transaction after fraud scoring. */
public enum TransactionStatus {
    APPROVED,
    PENDING_REVIEW,
    DECLINED
}
