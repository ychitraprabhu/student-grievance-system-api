package com.san.grievanceportal.exception;

import com.san.grievanceportal.dto.ErrorResponse;
import com.san.grievanceportal.model.GrievanceStatus;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void notFound_returns404WithMessageAndTimestamp() {
        ResponseEntity<ErrorResponse> response = handler.handleNotFound(new GrievanceNotFoundException(5L));

        assertEquals(404, response.getStatusCode().value());
        ErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(404, body.getStatus());
        assertEquals("No Grievance found with ID: 5", body.getMessage());
        assertNotNull(body.getTimestamp());
    }

    @Test
    void invalidTransition_returns409() {
        ResponseEntity<ErrorResponse> response = handler.handleInvalidTransition(
                new InvalidTransitionException(GrievanceStatus.SUBMITTED, GrievanceStatus.CLOSED));

        assertEquals(409, response.getStatusCode().value());
        assertEquals("Cannot move grievance from SUBMITTED to CLOSED", response.getBody().getMessage());
    }

    @Test
    void accessDenied_returns403() {
        ResponseEntity<ErrorResponse> response = handler.handleAccessDenied(new AccessDeniedException("nope"));

        assertEquals(403, response.getStatusCode().value());
        assertEquals("You do not have permission to perform this action", response.getBody().getMessage());
    }

    @Test
    void coordinatorNotFound_returns404() {
        ResponseEntity<ErrorResponse> response =
                handler.handleCoordinatorNotFound(new CoordinatorNotFoundException(7L));

        assertEquals(404, response.getStatusCode().value());
        assertEquals("Coordinator not found with id 7", response.getBody().getMessage());
    }

    @Test
    void unexpectedError_returns500WithoutLeakingDetails() {
        ResponseEntity<ErrorResponse> response =
                handler.handleUnexpected(new RuntimeException("secret database details"));

        assertEquals(500, response.getStatusCode().value());
        String message = response.getBody().getMessage();
        assertEquals("Something went wrong. Please try again later.", message);
        assertFalse(message.contains("secret"));
    }
}