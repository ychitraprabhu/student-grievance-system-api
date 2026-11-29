package com.san.grievanceportal.exception;

public class GrievanceNotFoundException extends RuntimeException {
    public GrievanceNotFoundException(Long id) {
        super("No Grievance found with ID: " + id);
    }
}
