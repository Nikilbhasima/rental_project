package com.my_housing.rental_backend.config.exception.handler;

import com.my_housing.rental_backend.config.exception.abstact.ExceptionHandler;
import com.my_housing.rental_backend.config.exception.custom.CustomRuntimeException;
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

@Slf4j
@ControllerAdvice
@Order(2)
@RequiredArgsConstructor
public class CustomRuntimeExceptionHandler extends ExceptionHandler<CustomRuntimeException> {

    private final CustomMessageSource customMessageSource;

    @org.springframework.web.bind.annotation.ExceptionHandler(CustomRuntimeException.class)
    protected ResponseEntity<Object> handleException(
            CustomRuntimeException ex, WebRequest request) {

        // Log exception with full request context
        generateExceptionLog("CustomRuntimeException", ex, request);

        // Set HTTP status
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

        // Build standardized error response
        final ApiError apiError = new ApiError(
                ResponseStatus.FAIL,
                httpStatus.value(),
                ex.getMessage(),
                "Please Contact Operator"
        );

        return handleExceptionInternal(ex, apiError, new HttpHeaders(), httpStatus, request);
    }

}