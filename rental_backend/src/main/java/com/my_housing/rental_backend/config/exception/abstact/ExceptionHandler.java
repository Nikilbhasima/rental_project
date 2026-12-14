package com.my_housing.rental_backend.config.exception.abstact;

import com.my_housing.rental_backend.config.response.CustomMessageSource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import jakarta.annotation.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Slf4j
public abstract class ExceptionHandler<T extends Exception> {

    // ✅ FIXED: Changed to your actual package name
    private static final List<String> SHOW_ERROR_BASE_PACKAGES = List.of("com.finalYearProject.playSlot");
    private static final String ERROR_EXCEPTION_ATTRIBUTE = "jakarta.servlet.error.exception";
    private static final int REQUEST_SCOPE = 0;

    protected CustomMessageSource customMessageSource;

    /**
     * Handle exception and return appropriate ResponseEntity
     */
    @ResponseBody
    protected abstract ResponseEntity<Object> handleException(T ex, WebRequest request);

    /**
     * Log exception details including stack trace from application packages
     */
    protected void generateExceptionLog(String methodName, Exception ex) {
        if (!log.isErrorEnabled()) return;

        log.error("========== Exception Handler ==========");
        log.error("Handler Method: {}", methodName);
        log.error("Exception Type: {}", ex.getClass().getSimpleName());
        log.error("Exception Message: {}", ex.getMessage());

        if (ex.getCause() != null) {
            log.error("Caused by: {} - {}", ex.getCause().getClass().getSimpleName(), ex.getCause().getMessage());
        }

        logRelevantStackTrace(ex);
        log.error("=======================================");
    }

    /**
     * Log only relevant stack trace elements
     */
    private void logRelevantStackTrace(Exception ex) {
        long count = Arrays.stream(ex.getStackTrace())
                .filter(this::isRelevantStackTraceElement)
                .count();

        if (count == 0) {
            log.error("No app-specific trace found. Logging first 5 elements:");
            Arrays.stream(ex.getStackTrace())
                    .limit(5)
                    .forEach(e -> log.error("  at {}.{}({}:{})",
                            e.getClassName(), e.getMethodName(), e.getFileName(), e.getLineNumber()));
        } else {
            log.error("App-specific stack trace:");
            Arrays.stream(ex.getStackTrace())
                    .filter(this::isRelevantStackTraceElement)
                    .forEach(e -> log.error("  at {}.{}({}:{})",
                            e.getClassName(), e.getMethodName(), e.getFileName(), e.getLineNumber()));
        }
    }

    /**
     * Check if stack trace element is from app packages
     */
    private boolean isRelevantStackTraceElement(StackTraceElement element) {
        return element.getLineNumber() > 0 &&
                SHOW_ERROR_BASE_PACKAGES.stream().anyMatch(pkg -> element.getClassName().startsWith(pkg));
    }

    /**
     * Log exception with request context (HTTP method, URI, headers)
     */
    protected void generateExceptionLog(String methodName, Exception ex, WebRequest request) {
        generateExceptionLog(methodName, ex);
        if (request instanceof ServletWebRequest servletWebRequest) {
            logRequestContext(servletWebRequest);
        }
    }

    /**
     * Log HTTP request details
     */
    private void logRequestContext(ServletWebRequest servletWebRequest) {
        try {
            var req = servletWebRequest.getRequest();
            log.error("Request: Method={}, URI={}, Query={}, Remote={}",
                    req.getMethod(), req.getRequestURI(), req.getQueryString(), req.getRemoteAddr());

            String ua = req.getHeader("User-Agent");
            if (ua != null) log.error("User-Agent: {}", ua);
        } catch (Exception e) {
            log.debug("Unable to log request context", e);
        }
    }

    /**
     * Handle exception internally with response commit check
     */
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            @Nullable Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {

        if (isResponseCommitted(request)) {
            log.warn("Response already committed for: {}", ex.getClass().getSimpleName());
            return null;
        }

        if (statusCode.value() == 500) {
            request.setAttribute(ERROR_EXCEPTION_ATTRIBUTE, ex, REQUEST_SCOPE);
        }

        return createResponseEntity(body, headers, statusCode);
    }

    /**
     * Check if response has already been committed
     */
    private boolean isResponseCommitted(WebRequest request) {
        if (request instanceof ServletWebRequest swr) {
            HttpServletResponse response = swr.getResponse();
            return response != null && response.isCommitted();
        }
        return false;
    }

    /**
     * Create ResponseEntity with optional headers and body
     */
    protected ResponseEntity<Object> createResponseEntity(
            @Nullable Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode) {

        HttpHeaders responseHeaders = Objects.requireNonNullElse(headers, new HttpHeaders());
        return new ResponseEntity<>(body, responseHeaders, statusCode);
    }

    /**
     * Safely get exception message
     */
    protected String getExceptionMessage(Exception ex) {
        String msg = ex.getMessage();
        return (msg != null && !msg.isBlank()) ? msg : ex.getClass().getSimpleName();
    }

    /**
     * Get localized message from message source
     */
    protected String getLocalizedMessage(String code, Object... args) {
        if (customMessageSource != null) return customMessageSource.get(code, args);
        return code;
    }

    /**
     * Get localized message with fallback
     */
    protected String getLocalizedMessageOrDefault(String code, String defaultMessage, Object... args) {
        if (customMessageSource != null) {
            try {
                return customMessageSource.get(code, args);
            } catch (Exception e) {
                log.debug("Cannot get localized message for code: {}", code);
            }
        }
        return defaultMessage;
    }

    /**
     * Extract request URI from WebRequest
     */
    protected String extractRequestPath(WebRequest request) {
        if (request instanceof ServletWebRequest swr) {
            return swr.getRequest().getRequestURI();
        }
        return "";
    }
}