package com.fmi.cooking.recipes.exception;

public class InvalidEntityActionException extends RuntimeException {
    public InvalidEntityActionException(String message) {
        super(message);
    }

    public InvalidEntityActionException(String message, Throwable cause) {
        super(message, cause);
    }
}
