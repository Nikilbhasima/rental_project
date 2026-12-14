package com.my_housing.rental_backend.config.exception.handler;

import com.my_housing.rental_backend.config.exception.abstact.ExceptionHandler;
import com.my_housing.rental_backend.config.exception.custom.NotFoundException;
import com.my_housing.rental_backend.config.exception.response_body.ApiError;
import com.my_housing.rental_backend.config.response.CustomMessageSource;
import com.my_housing.rental_backend.enums.ResponseStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.WebRequest;

/**
 * @author Nikil Bhasima
 * @created 2/8/2026
 **/
@Slf4j
@ControllerAdvice
@Order(1)
@RequiredArgsConstructor
public class NotFoundExceptionHandler extends ExceptionHandler<NotFoundException> {

    private final CustomMessageSource customMessageSource;

    @org.springframework.web.bind.annotation.ExceptionHandler(NotFoundException.class)
    protected ResponseEntity<Object> handleException(
            NotFoundException ex, WebRequest request) {

        // Log exception with full context
        generateExceptionLog("NotFoundException", ex, request);

        // Set appropriate HTTP status
        HttpStatus httpStatus = HttpStatus.NOT_FOUND;

        // Build standardized error response
        final ApiError apiError = new ApiError(
                ResponseStatus.FAIL,
                httpStatus.value(),
                ex.getMessage(),
                "Please contact operator"
        );

        return handleExceptionInternal(ex, apiError, new HttpHeaders(), httpStatus, request);
    }


}