package com.EMS.ems.exception;

/** Signals that a requested employee operation violates an EMS business rule. */
public class BusinessRuleViolationException extends RuntimeException {

    /** Creates a business-rule error with a message safe to return to the caller. */
    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
