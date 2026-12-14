package com.my_housing.rental_backend.config.response;

import lombok.*;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.lang.reflect.Method;


@RestControllerAdvice
@RequiredArgsConstructor
public class MyResponseInterceptor implements ResponseBodyAdvice<Object> {

    private final CustomMessageSource customMessageSource;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        Method method = (Method) returnType.getMember();
        return method.isAnnotationPresent(MessageParameter.class);
    }

    @Override
    public Object beforeBodyWrite(Object body,
                                  MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request,
                                  ServerHttpResponse response) {
        Method method = (Method) returnType.getMember();
        if (method.isAnnotationPresent(MessageParameter.class)) {
            MessageParameter annotation = method.getAnnotation(MessageParameter.class);
            String message = annotation.message();
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setData(body);
            apiResponse.setMessage(message);
            return apiResponse;
        }
        return null;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ApiResponse {
        private String message;
        private Object data;
    }

    private String buildMessage(String message, String sources) {
        return customMessageSource.get(message, customMessageSource.get(sources));
    }

}