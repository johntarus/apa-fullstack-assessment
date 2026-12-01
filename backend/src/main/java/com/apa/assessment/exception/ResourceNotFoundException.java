package com.apa.assessment.exception;

// Thrown when an entity is not found -> 404
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
