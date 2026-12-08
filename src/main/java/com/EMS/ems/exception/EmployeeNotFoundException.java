package com.EMS.ems.exception;

/** Signals that an employee requested by the caller does not exist. */
public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
