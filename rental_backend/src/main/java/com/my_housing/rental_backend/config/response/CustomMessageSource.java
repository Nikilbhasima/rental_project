package com.my_housing.rental_backend.config.response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class CustomMessageSource {

    private final MessageSource messageSource;

    private static final Logger logger = LoggerFactory.getLogger(CustomMessageSource.class);

    public CustomMessageSource() {
        ReloadableResourceBundleMessageSource reloadableResourceBundleMessageSource
                = new ReloadableResourceBundleMessageSource();
        reloadableResourceBundleMessageSource.setBasenames("classpath:message");
        reloadableResourceBundleMessageSource.setDefaultEncoding("UTF-8");
        reloadableResourceBundleMessageSource.setCacheSeconds(5);
        this.messageSource = reloadableResourceBundleMessageSource;
    }

    public String get(String code) {
        try {
            return messageSource.getMessage(code, null, Locale.ENGLISH);
        } catch (NoSuchMessageException e) {
            logger.error(e.getMessage());
            return code;
        }
    }

    public String get(String code, Object... object) {
        return messageSource.getMessage(code, object, Locale.ENGLISH);
    }

}
