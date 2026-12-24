package com.clipify.CustomExceptions;

public class ResetPasswordWindowExpiredException extends RuntimeException {
    public ResetPasswordWindowExpiredException(String message) {
        super(message);
    }
}
