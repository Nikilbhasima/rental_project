package com.my_housing.rental_backend.config.exception.handler;

import com.my_housing.rental_backend.config.exception.abstact.ExceptionHandler;
import com.my_housing.rental_backend.config.exception.response_body.ApiError;
import com.my_housing.rental_backend.config.response.CustomMessageSource;
import com.my_housing.rental_backend.enums.ResponseStatus;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.logging.Logger;

/**
 * @author Nikil Bhasima
 * @created 2/15/2026
 **/
@ControllerAdvice
@Order(2)
public class GenericExceptionHandler extends ExceptionHandler<Exception> {

    private final Logger logger = Logger.getLogger(GenericExceptionHandler.class.getName());

    public GenericExceptionHandler(CustomMessageSource customMessageSource) {
        this.customMessageSource = customMessageSource;
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(value
            = {Exception.class})
    protected ResponseEntity<Object> handleException(
            Exception ex, WebRequest request) {
        logger.info(ex.getMessage());
        HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        final ApiError apiError = new ApiError(ResponseStatus.FAIL,
                httpStatus.value(),
                ex.getMessage(),
                customMessageSource.get("please.contact.operator"));
        return handleExceptionInternal(ex, apiError, new HttpHeaders(), httpStatus, request);
    }
}
