package com.sentinelpay.exception;

/** Thrown when a request is syntactically valid but violates a business rule. Mapped to HTTP 409. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
