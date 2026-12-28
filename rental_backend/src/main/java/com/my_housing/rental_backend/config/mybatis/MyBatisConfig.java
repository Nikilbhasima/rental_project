package com.my_housing.rental_backend.config.mybatis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * Registers MyBatis mappers for the house/flat/room structure queries.
 * Scoped to that one package so JPA repositories elsewhere are untouched;
 * MyBatis shares the application's (JPA) datasource.
 */
@Configuration
@MapperScan("com.my_housing.rental_backend.core.house.mapper")
public class MyBatisConfig {
}
