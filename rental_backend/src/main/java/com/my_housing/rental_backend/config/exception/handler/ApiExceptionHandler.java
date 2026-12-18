package com.my_housing.rental_backend.config.exception.handler;

import com.my_housing.rental_backend.config.exception.custom.ConflictException;
import com.my_housing.rental_backend.config.exception.response_body.ApiError;
import com.my_housing.rental_backend.enums.ResponseStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Front handler (runs before the generic ones) that keeps the project's ApiError shape
 * but uses the right HTTP status: 409 for state conflicts, 400 for validation.
 * NotFoundException keeps going to NotFoundExceptionHandler (404).
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    @ExceptionHandler(ConflictException.class)
    ResponseEntity<ApiError> handleConflict(ConflictException ex) {
        log.debug("Conflict: {}", ex.getMessage());
        HttpStatus status = HttpStatus.CONFLICT;
        return ResponseEntity.status(status)
                .body(new ApiError(ResponseStatus.FAIL, status.value(), ex.getMessage(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> (fe.getField() + ": " + fe.getDefaultMessage()))
                .toList();
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = errors.isEmpty() ? "Validation failed" : errors.get(0);
        ApiError body = new ApiError(ResponseStatus.FAIL, status.value(), message,
                errors.isEmpty() ? "Validation failed" : String.join("; ", errors));
        body.setErrors(errors.isEmpty() ? List.of("Validation failed") : errors);
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(new ApiError(ResponseStatus.FAIL, status.value(),
                        "Request body is not valid.", "Request body is not valid."));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ApiError> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        HttpStatus status = HttpStatus.UNSUPPORTED_MEDIA_TYPE;
        return ResponseEntity.status(status)
                .body(new ApiError(ResponseStatus.FAIL, status.value(), ex.getMessage(), ex.getMessage()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ApiError> handleNoResource(NoResourceFoundException ex) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        return ResponseEntity.status(status)
                .body(new ApiError(ResponseStatus.FAIL, status.value(), "Not found.", "Not found."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(new ApiError(ResponseStatus.FAIL, status.value(), ex.getMessage(), ex.getMessage()));
    }

}
