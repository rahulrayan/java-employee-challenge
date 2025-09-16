package com.reliaquest.api.exception;

public class EmployeeApiClientException extends RuntimeException {

    public EmployeeApiClientException(String message, Throwable cause) {
        super(message, cause);
    }

    public EmployeeApiClientException(String message) {
        super(message);
    }
}
