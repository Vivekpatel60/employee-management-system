
package com.EMS.ems.exception;

public class DuplicateEmployeeDataException
        extends IllegalArgumentException {

    public DuplicateEmployeeDataException(String message) {
        super(message);
    }
}
