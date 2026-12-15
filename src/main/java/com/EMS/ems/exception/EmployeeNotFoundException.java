
package com.EMS.ems.exception;

public class EmployeeNotFoundException
        extends IllegalArgumentException {

    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
