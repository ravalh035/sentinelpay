package com.sentinelpay.fraud.dto;

import com.sentinelpay.fraud.AlertStatus;
import jakarta.validation.constraints.NotNull;

public record ReviewAlertRequest(
        @NotNull AlertStatus resolution,   // CONFIRMED_FRAUD or DISMISSED
        String note
) {}
