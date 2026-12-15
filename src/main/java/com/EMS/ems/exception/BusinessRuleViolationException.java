
package com.EMS.ems.exception;

public class BusinessRuleViolationException
        extends IllegalArgumentException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
