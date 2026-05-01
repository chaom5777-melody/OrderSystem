package com.ordersystem.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
        @Value("${app.cors.allowed-origins:http://localhost:3000,http://127.0.0.1:3000}")
        private String allowedOrigins;
        @Autowired
        private AuthInterceptor authInterceptor;
        @Autowired
        private RateLimitInterceptor rateLimitInterceptor;
        @Autowired
        private RequestLoggingInterceptor requestLoggingInterceptor;
        @Autowired
        private AdminAuthInterceptor adminAuthInterceptor;

        @Override
        public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                                .allowedOrigins(parseAllowedOrigins())
                                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                                .allowedHeaders("Authorization", "Content-Type", "X-Requested-With")
                                .allowCredentials(true)
                                .maxAge(3600);
        }

        private String[] parseAllowedOrigins() {
                return allowedOrigins.split("\\s*,\\s*");
        }

        @Override
        public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(requestLoggingInterceptor)
                                .addPathPatterns("/api/**");
                registry.addInterceptor(rateLimitInterceptor)
                                .addPathPatterns("/api/**")
                                .excludePathPatterns("/api/auth/**");
                registry.addInterceptor(authInterceptor)
                                .addPathPatterns("/api/**")
                                .excludePathPatterns("/api/auth/**", "/api/orders/**", "/api/products/**",
                                                "/api/categories/**", "/api/upload/**", "/api/stores/**",
                                                "/api/analysis/**", "/api/recommendations/**");
                registry.addInterceptor(adminAuthInterceptor)
                                .addPathPatterns("/api/admin/**");
        }

        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/static/**")
                                .addResourceLocations("classpath:/static/")
                                .setCachePeriod(31536000);
        }
}
