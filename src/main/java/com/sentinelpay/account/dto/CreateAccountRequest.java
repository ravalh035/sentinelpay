package com.sentinelpay.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotBlank String holderName,
        @NotBlank @Pattern(regexp = "[A-Z]{2}", message = "homeCountry must be an ISO alpha-2 code") String homeCountry,
        @NotBlank @Pattern(regexp = "[A-Z]{3}", message = "currency must be an ISO 4217 code") String currency,
        @NotNull @DecimalMin(value = "0.00", message = "openingBalance cannot be negative") BigDecimal openingBalance
) {}
