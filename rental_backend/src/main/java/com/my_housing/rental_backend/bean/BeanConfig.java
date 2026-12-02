package com.my_housing.rental_backend.bean;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class BeanConfig {

    @Bean
    Clock clock() { return Clock.systemUTC(); }

}
