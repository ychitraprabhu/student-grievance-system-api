package com.san.grievanceportal.exception;

import com.san.grievanceportal.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(GrievanceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(GrievanceNotFoundException ex) {
        ErrorResponse error = new ErrorResponse();

        int status = HttpStatus.NOT_FOUND.value();
        error.setStatus(status);

        String message = ex.getMessage();
        error.setMessage(message);

        LocalDateTime timestamp = LocalDateTime.now();
        error.setTimestamp(timestamp);

        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
}
