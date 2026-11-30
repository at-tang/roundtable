package com.at_tang.roundtable_api.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Sync is still authenticated by Spring Security, but must allow first-time users.
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/private/**")
                .excludePathPatterns("/api/private/auth/sync-user");
    }
} 
