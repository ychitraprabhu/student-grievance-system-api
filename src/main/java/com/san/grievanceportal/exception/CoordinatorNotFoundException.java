package com.san.grievanceportal.exception;

public class CoordinatorNotFoundException extends RuntimeException {
    public CoordinatorNotFoundException(Long id) {
        super("Coordinator not found with id " + id);
    }
}