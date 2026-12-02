package com.sentinelpay.fraud;

/** Outcome of scoring a transaction against the rule engine. */
public enum FraudDecision {
    APPROVE,
    REVIEW,
    DECLINE
}
