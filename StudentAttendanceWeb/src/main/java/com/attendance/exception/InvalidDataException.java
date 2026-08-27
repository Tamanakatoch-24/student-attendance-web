package com.attendance.exception;

/** Thrown when user-supplied data fails validation. */
public class InvalidDataException extends Exception {
    public InvalidDataException(String message) {
        super(message);
    }
}
