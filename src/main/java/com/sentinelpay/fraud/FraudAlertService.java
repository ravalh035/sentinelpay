package com.sentinelpay.fraud;

import com.sentinelpay.exception.BusinessRuleException;
import com.sentinelpay.exception.ResourceNotFoundException;
import com.sentinelpay.fraud.dto.FraudAlertDto;
import com.sentinelpay.fraud.dto.ReviewAlertRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FraudAlertService {

    private final FraudAlertRepository alertRepository;

    @Transactional
    public FraudAlert raise(String transactionReference, String accountNumber,
                            FraudEvaluation evaluation) {
        FraudAlert alert = FraudAlert.builder()
                .transactionReference(transactionReference)
                .accountNumber(accountNumber)
                .riskScore(evaluation.score())
                .decision(evaluation.decision())
                .reasons(evaluation.reasonSummary())
                .status(AlertStatus.OPEN)
                .build();
        return alertRepository.save(alert);
    }

    @Transactional(readOnly = true)
    public List<FraudAlertDto> listOpen() {
        return alertRepository.findByStatusOrderByRiskScoreDesc(AlertStatus.OPEN)
                .stream().map(FraudAlertDto::from).toList();
    }

    @Transactional(readOnly = true)
    public FraudAlertDto get(Long id) {
        return FraudAlertDto.from(require(id));
    }

    @Transactional
    public FraudAlertDto review(Long id, ReviewAlertRequest request, String analystEmail) {
        if (request.resolution() == AlertStatus.OPEN) {
            throw new BusinessRuleException("Resolution must be CONFIRMED_FRAUD or DISMISSED");
        }
        FraudAlert alert = require(id);
        if (alert.getStatus() != AlertStatus.OPEN) {
            throw new BusinessRuleException("Alert " + id + " is already resolved");
        }
        alert.setStatus(request.resolution());
        alert.setReviewedBy(analystEmail);
        alert.setReviewNote(request.note());
        return FraudAlertDto.from(alertRepository.save(alert));
    }

    private FraudAlert require(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FraudAlert", id));
    }
}
