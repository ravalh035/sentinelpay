package com.sentinelpay;

import com.sentinelpay.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * SentinelPay — a transaction monitoring and fraud-scoring service.
 *
 * Each incoming transaction is run through a configurable rule engine that
 * produces a risk score (0–100) and a decision (APPROVE / REVIEW / DECLINE).
 * Flagged transactions raise a fraud alert for an analyst to action.
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableConfigurationProperties(AppProperties.class)
public class SentinelPayApplication {

    public static void main(String[] args) {
        SpringApplication.run(SentinelPayApplication.class, args);
    }
}
