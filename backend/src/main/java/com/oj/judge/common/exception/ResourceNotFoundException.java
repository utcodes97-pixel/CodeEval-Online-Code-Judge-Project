package com.oj.judge.common.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
    public ResourceNotFoundException(String resource, Object id) {
        super("%s not found with identifier: %s".formatted(resource, id));
    }
}
