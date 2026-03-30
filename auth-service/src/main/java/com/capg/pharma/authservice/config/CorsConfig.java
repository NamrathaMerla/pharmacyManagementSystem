package com.capg.pharma.authservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/*
 * CorsConfig Class
 *
 * Enables CORS so the Swagger UI (served from auth-service port 9091)
 * can fetch OpenAPI specs from other services (ports 9092-9096) without
 * browser cross-origin errors.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Configuration
public class CorsConfig {

    /* Method: corsConfigurer
     * Description: Allows cross-origin requests from any localhost port.
     *              This is needed for the aggregated Swagger UI to fetch
     *              specs from all other microservices.
     * @return WebMvcConfigurer with CORS rules applied
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOriginPatterns("http://localhost:*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }
}
