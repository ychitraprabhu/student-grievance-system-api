package com.san.grievanceportal.exception;

import com.san.grievanceportal.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();

        for(FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ErrorResponse error = new ErrorResponse();

        int status = HttpStatus.BAD_REQUEST.value();
        error.setStatus(status);

        error.setMessage("Validation failed");

        LocalDateTime timestamp = LocalDateTime.now();
        error.setTimestamp(timestamp);

        error.setErrors(fieldErrors);

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

}
