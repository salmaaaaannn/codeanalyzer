package com.codeguard.exception;

/**
 * Custom runtime exception representing failures during Git clone, fetch, or checkout operations.
 */
public class GitCloneException extends RuntimeException {

    public GitCloneException(String message) {
        super(message);
    }

    public GitCloneException(String message, Throwable cause) {
        super(message, cause);
    }
}
