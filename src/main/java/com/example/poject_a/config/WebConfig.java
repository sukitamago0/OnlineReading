package com.example.poject_a.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射 /uploads/** 到桌面文件夹
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:C:/Users/16620/Desktop/uploads/");
    }
}