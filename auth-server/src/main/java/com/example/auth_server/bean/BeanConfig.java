package com.example.auth_server.bean;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/9/26
 */
@Configuration
public class BeanConfig {

    @Bean
    Clock clock() { return Clock.systemUTC(); }

}
