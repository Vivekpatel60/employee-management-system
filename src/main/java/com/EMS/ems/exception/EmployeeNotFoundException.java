package com.EMS.ems.exception;

/** Signals that an employee requested by the caller does not exist. */
public class EmployeeNotFoundException extends RuntimeException {

    /** Creates a not-found error for an employee lookup or operation. */
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
