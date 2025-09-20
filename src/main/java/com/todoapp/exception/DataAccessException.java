package com.todoapp.exception;

/**
 * Exception thrown when data access operations fail.
 */
public class DataAccessException extends TodoException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}

