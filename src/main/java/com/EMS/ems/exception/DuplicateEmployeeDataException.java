package com.EMS.ems.exception;

/** Signals that employee data conflicts with an existing employee. */
public class DuplicateEmployeeDataException extends RuntimeException {

    public DuplicateEmployeeDataException(String message) {
        super(message);
    }
}
