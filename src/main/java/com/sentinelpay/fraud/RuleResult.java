package com.sentinelpay.fraud;

/**
 * The contribution of a single rule: a risk weight (0–100) and a human-readable
 * reason. A weight of 0 means the rule did not fire.
 */
public record RuleResult(String ruleName, int weight, String reason) {

    public static RuleResult notTriggered(String ruleName) {
        return new RuleResult(ruleName, 0, null);
    }

    public static RuleResult triggered(String ruleName, int weight, String reason) {
        return new RuleResult(ruleName, weight, reason);
    }

    public boolean triggered() {
        return weight > 0;
    }
}
