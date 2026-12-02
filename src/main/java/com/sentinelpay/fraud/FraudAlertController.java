package com.sentinelpay.fraud;

import com.sentinelpay.fraud.dto.FraudAlertDto;
import com.sentinelpay.fraud.dto.ReviewAlertRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fraud-alerts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ANALYST','ADMIN')")
@Tag(name = "Fraud alerts", description = "Review and resolve fraud alerts (ANALYST/ADMIN)")
public class FraudAlertController {

    private final FraudAlertService alertService;

    @GetMapping
    @Operation(summary = "List open fraud alerts, highest risk first")
    public List<FraudAlertDto> listOpen() {
        return alertService.listOpen();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch a single fraud alert")
    public FraudAlertDto get(@PathVariable Long id) {
        return alertService.get(id);
    }

    @PatchMapping("/{id}/review")
    @Operation(summary = "Resolve an alert as CONFIRMED_FRAUD or DISMISSED")
    public FraudAlertDto review(@PathVariable Long id,
                                @Valid @RequestBody ReviewAlertRequest request,
                                @AuthenticationPrincipal UserDetails analyst) {
        return alertService.review(id, request, analyst.getUsername());
    }
}
