package com.wealthcdioapimanagement.exception;

public class IntersectionNotFoundException extends RuntimeException {
    public IntersectionNotFoundException(Long id) {
        super("Intersection not found with id: " + id);
    }
}
