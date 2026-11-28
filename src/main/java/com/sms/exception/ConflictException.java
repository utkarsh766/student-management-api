package com.sms.exception;

/** Thrown when a request clashes with existing data (duplicate value, or record still in use). */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
