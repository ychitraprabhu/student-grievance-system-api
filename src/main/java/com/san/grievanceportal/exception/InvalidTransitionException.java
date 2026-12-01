package com.san.grievanceportal.exception;

import com.san.grievanceportal.model.GrievanceStatus;

public class InvalidTransitionException extends RuntimeException {
    public InvalidTransitionException(GrievanceStatus from, GrievanceStatus to) {
        super("Cannot move grievance from " + from + " to " + to);
    }
}