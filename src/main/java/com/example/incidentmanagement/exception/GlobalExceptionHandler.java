package com.example.incidentmanagement.exception;


import com.example.incidentmanagement.domain.InvalidIncidentStatusTransitionException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidIncidentStatusTransitionException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleInvalidTransition(
            InvalidIncidentStatusTransitionException exception
    ) {
        return Map.of("message", exception.getMessage());
    }
}