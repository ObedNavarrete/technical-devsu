package com.qk.mscuenta.exception;

/**
 * Exception thrown when an operation cannot be performed due to invalid state or conditions
 */
public class InvalidOperationException extends RuntimeException {
    public InvalidOperationException(String message) {
        super(message);
    }

    public InvalidOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}

