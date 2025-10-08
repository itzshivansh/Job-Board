package com.example.jobboard.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
        // 👉 If uploads folder is in project root (same level as pom.xml)

        // If uploads folder is outside, use absolute path like:
        // .addResourceLocations("file:C:/Users/sujal/Downloads/job-board/job-board/uploads/");
    }
}
