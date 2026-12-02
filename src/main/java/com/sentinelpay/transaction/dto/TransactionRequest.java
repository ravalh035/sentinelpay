package com.sentinelpay.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record TransactionRequest(
        @NotBlank String accountNumber,
        @NotNull @DecimalMin(value = "0.01", message = "amount must be positive") BigDecimal amount,
        @NotBlank @Pattern(regexp = "[A-Z]{2}", message = "originCountry must be an ISO alpha-2 code")
        String originCountry,
        @NotBlank String merchantId,
        String merchantCategory
) {}
