package com.example.WorkforceMgmtAssignment.common.exception;



import com.example.WorkforceMgmtAssignment.common.model.response.Response;
import com.example.WorkforceMgmtAssignment.common.model.response.ResponseStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class CustomExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public final ResponseEntity<Response<Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        ResponseStatus status = new ResponseStatus(
                StatusCode.NOT_FOUND.getCode(),
                ex.getMessage()
        );
        return new ResponseEntity<>(
                new Response<>(null, status),
                HttpStatus.NOT_FOUND
        );
    }

    @ExceptionHandler(Exception.class)
    public final ResponseEntity<Response<Object>> handleAllExceptions(Exception ex) {
        ResponseStatus status = new ResponseStatus(
                StatusCode.INTERNAL_SERVER_ERROR.getCode(),
                "An unexpected error occurred: " + ex.getMessage()
        );
        return new ResponseEntity<>(
                new Response<>(null, status),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}