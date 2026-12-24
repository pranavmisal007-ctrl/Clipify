package com.clipify.CustomExceptions;

public class SubdomainExistsException extends RuntimeException {
    public SubdomainExistsException(String message) {
        super(message);
    }
}
