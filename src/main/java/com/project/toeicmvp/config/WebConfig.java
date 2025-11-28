package com.project.toeicmvp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
            .useRegisteredExtensionsOnly(false)  // Allow unregistered extensions
            .mediaType("css", MediaType.valueOf("text/css"))
            .mediaType("js", MediaType.valueOf("application/javascript"))
            .mediaType("ico", MediaType.valueOf("image/x-icon"))
            .mediaType("html", MediaType.TEXT_HTML)
            .mediaType("json", MediaType.APPLICATION_JSON)
            .mediaType("png", MediaType.IMAGE_PNG)
            .mediaType("jpg", MediaType.IMAGE_JPEG)
            .mediaType("jpeg", MediaType.IMAGE_JPEG)
            .mediaType("gif", MediaType.IMAGE_GIF)
            .mediaType("svg", MediaType.valueOf("image/svg+xml"))
            .mediaType("woff", MediaType.valueOf("font/woff"))
            .mediaType("woff2", MediaType.valueOf("font/woff2"))
            .mediaType("ttf", MediaType.valueOf("font/ttf"))
            .mediaType("eot", MediaType.valueOf("application/vnd.ms-fontobject"));
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map /static/** to static resources
        registry
            .addResourceHandler("/static/**")
            .addResourceLocations("classpath:/static/")
            .setCachePeriod(3600);
        
        // Map /css/** to static/css/
        registry
            .addResourceHandler("/css/**")
            .addResourceLocations("classpath:/static/css/")
            .setCachePeriod(3600);
        
        // Map /js/** to static/js/
        registry
            .addResourceHandler("/js/**")
            .addResourceLocations("classpath:/static/js/")
            .setCachePeriod(3600);
        
        // Map /images/** to static/images/
        registry
            .addResourceHandler("/images/**")
            .addResourceLocations("classpath:/static/images/")
            .setCachePeriod(3600);
        
        // Map favicon.ico to static directory
        registry
            .addResourceHandler("/favicon.ico")
            .addResourceLocations("classpath:/static/favicon.ico")
            .setCachePeriod(86400); // Cache favicon for 1 day
    }
}
