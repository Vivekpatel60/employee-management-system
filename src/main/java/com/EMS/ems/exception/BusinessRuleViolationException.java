package com.EMS.ems.exception;

/** Signals that a requested employee operation violates an EMS business rule. */
public class BusinessRuleViolationException extends RuntimeException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
