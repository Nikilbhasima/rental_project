package com.my_housing.rental_backend.config.web;

import com.my_housing.rental_backend.core.file.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Serves uploaded room photos / citizenship cards at /uploads/** (GET /uploads/** is permitted in SecurityConfig).
 * This single handler replaces the per-folder handlers (/profile_picture/**, /document/**, ...)
 * from the selenium project's WebConfig: every stored file lives under app.upload-dir/<folder>/,
 * so /uploads/** already covers rooms/, citizenship/, etc. CORS is configured in SecurityConfig here.
 */
@Configuration
@RequiredArgsConstructor
public class UploadsWebConfig implements WebMvcConfigurer {

    private final FileStorageService fileStorageService;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = fileStorageService.uploadDir().toUri().toString();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
    }
}
