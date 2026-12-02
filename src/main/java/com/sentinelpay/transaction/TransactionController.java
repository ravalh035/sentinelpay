package com.sentinelpay.transaction;

import com.sentinelpay.transaction.dto.TransactionRequest;
import com.sentinelpay.transaction.dto.TransactionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Submit transactions for fraud scoring and view history")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @Operation(summary = "Submit a transaction; it is scored and either approved, held for review, or declined")
    public ResponseEntity<TransactionResponse> submit(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.process(request));
    }

    @GetMapping
    @Operation(summary = "List transactions for an account, newest first")
    public List<TransactionResponse> history(@RequestParam String accountNumber) {
        return transactionService.history(accountNumber);
    }

    @GetMapping("/{reference}")
    @Operation(summary = "Fetch a single transaction by its reference")
    public TransactionResponse get(@PathVariable String reference) {
        return transactionService.get(reference);
    }
}
