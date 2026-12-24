package com.clipify.CustomExceptions;

public class DataUpdationException extends RuntimeException {
    public DataUpdationException(String message) {
        super(message);
    }
}
