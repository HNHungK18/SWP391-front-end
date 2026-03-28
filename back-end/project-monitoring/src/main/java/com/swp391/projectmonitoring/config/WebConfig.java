package com.swp391.projectmonitoring.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.cors.allowed-origins:}")
    private String allowedOrigins;

    private final AdminAuthorizationInterceptor adminAuthorizationInterceptor;
    private final LecturerAuthorizationInterceptor lecturerAuthorizationInterceptor;
    private final StudentAuthorizationInterceptor studentAuthorizationInterceptor;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if (StringUtils.hasText(allowedOrigins)) {
            String[] origins = StringUtils.commaDelimitedListToStringArray(allowedOrigins);
            registry.addMapping("/api/**")
                    .allowedOrigins(origins)
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .exposedHeaders("Authorization")
                    .allowCredentials(true)
                    .maxAge(3600);
            return;
        }

        registry.addMapping("/api/**")
                .allowedOriginPatterns("http://localhost:*", "http://127.0.0.1:*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Authorization")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminAuthorizationInterceptor)
                .addPathPatterns("/api/admin/**");
        registry.addInterceptor(lecturerAuthorizationInterceptor)
                .addPathPatterns("/api/lecturer/**");
        registry.addInterceptor(studentAuthorizationInterceptor)
            .addPathPatterns("/api/student/**");
    }
}
