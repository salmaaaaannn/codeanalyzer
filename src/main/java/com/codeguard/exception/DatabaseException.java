package com.codeguard.exception;

/**
 * Custom runtime exception representing database connectivity and query failures.
 * Encapsulates lower-level SQLExceptions without exposing sensitive credentials.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
