package com.my_housing.rental_backend.config.exception.response_body;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.my_housing.rental_backend.enums.ResponseStatus;
import lombok.Data;

import java.util.Collections;
import java.util.List;

@Data
public class ApiError {

    private ResponseStatus success;

    private int httpCode;

    @JsonProperty("message")
    private String message;

    @JsonProperty("errors")
    private List<String> errors;


    public ApiError(ResponseStatus success, int httpCode, String message, String error) {
        this.success = success;
        this.httpCode = httpCode;
        this.message = message;
        this.errors = Collections.singletonList(error);
    }

}
