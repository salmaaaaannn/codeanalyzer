package com.codeguard.exception;

/**
 * Custom runtime exception representing static analysis, AST parsing, or analyzer coordinator errors.
 */
public class AnalysisException extends RuntimeException {

    public AnalysisException(String message) {
        super(message);
    }

    public AnalysisException(String message, Throwable cause) {
        super(message, cause);
    }
}
