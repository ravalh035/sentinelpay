package com.sentinelpay.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

/**
 * Strongly-typed, validated binding of the {@code sentinelpay.*} configuration tree.
 */
@Validated
@ConfigurationProperties(prefix = "sentinelpay")
public record AppProperties(Security security, Fraud fraud) {

    public record Security(Jwt jwt) {
        public record Jwt(
                @NotBlank String secret,
                @Positive long expirationMinutes
        ) {}
    }

    public record Fraud(
            int reviewThreshold,
            int declineThreshold,
            Velocity velocity,
            Amount amount
    ) {
        public record Velocity(int windowMinutes, int maxTransactions) {}
        public record Amount(BigDecimal highValue) {}
    }
}
