package com.sentinelpay.fraud;

/**
 * A single fraud-detection heuristic. Implementations are Spring beans, so new
 * rules are added simply by dropping a new {@code @Component} into the rules
 * package — the engine discovers and runs them automatically.
 */
public interface FraudRule {

    /** Stable identifier used in alerts and logs. */
    String name();

    /** Evaluate the transaction context and return this rule's risk contribution. */
    RuleResult evaluate(RuleContext context);
}
