package com.EMS.ems.exception;

/** Signals that employee data conflicts with an existing employee. */
public class DuplicateEmployeeDataException extends RuntimeException {

    /** Creates a conflict error for employee data that must be unique. */
    public DuplicateEmployeeDataException(String message) {
        super(message);
    }
}
