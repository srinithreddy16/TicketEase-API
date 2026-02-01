package com.ticketease.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static String path(HttpServletRequest request) {
        return request != null ? request.getRequestURI() : null;
    }

    private static Map<String, Object> errorResponse(HttpStatus status, String error, String message, String path) {
        Map<String, Object> map = new HashMap<>();
        map.put("timestamp", LocalDateTime.now());
        map.put("status", status.value());
        map.put("error", error);
        map.put("message", message);
        map.put("path", path);
        return map;
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public Map<String, Object> handleResourceNotFoundException(ResourceNotFoundException ex, HttpServletRequest request) {
        return errorResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), path(request));
    }

    @ExceptionHandler(InvalidTicketStatusException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public Map<String, Object> handleInvalidTicketStatusException(InvalidTicketStatusException ex, HttpServletRequest request) {
        return errorResponse(HttpStatus.BAD_REQUEST, "Invalid Ticket Status", ex.getMessage(), path(request));
    }

    @ExceptionHandler(UnauthorizedActionException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ResponseBody
    public Map<String, Object> handleUnauthorizedActionException(UnauthorizedActionException ex, HttpServletRequest request) {
        return errorResponse(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), path(request));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public Map<String, Object> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null
                                ? fieldError.getDefaultMessage()
                                : "Validation failed for this field",
                        (existing, replacement) -> existing
                ));
        Map<String, Object> response = errorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                "One or more validation errors occurred",
                path(request)
        );
        response.put("errors", fieldErrors);
        return response;
    }

    @ExceptionHandler(TicketNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public Map<String, Object> handleTicketNotFoundException(TicketNotFoundException ex, HttpServletRequest request) {
        return errorResponse(HttpStatus.NOT_FOUND, "Ticket Not Found", ex.getMessage(), path(request));
    }

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public Map<String, Object> handleUserNotFoundException(UserNotFoundException ex, HttpServletRequest request) {
        return errorResponse(HttpStatus.NOT_FOUND, "User Not Found", ex.getMessage(), path(request));
    }

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    @ResponseBody
    public Map<String, Object> handleUsernameAlreadyExistsException(UsernameAlreadyExistsException ex, HttpServletRequest request) {
        return errorResponse(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), path(request));
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public Map<String, Object> handleInvalidStatusTransitionException(InvalidStatusTransitionException ex, HttpServletRequest request) {
        Map<String, Object> response = errorResponse(HttpStatus.BAD_REQUEST, "Invalid Status Transition", ex.getMessage(), path(request));
        response.put("fromStatus", ex.getFromStatus().name());
        response.put("toStatus", ex.getToStatus().name());
        return response;
    }

    @ExceptionHandler(TicketNotAssignableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public Map<String, Object> handleTicketNotAssignableException(TicketNotAssignableException ex, HttpServletRequest request) {
        Map<String, Object> response = errorResponse(HttpStatus.BAD_REQUEST, "Ticket Not Assignable", ex.getMessage(), path(request));
        response.put("ticketId", ex.getTicketId());
        response.put("ticketStatus", ex.getStatus().name());
        return response;
    }
}
