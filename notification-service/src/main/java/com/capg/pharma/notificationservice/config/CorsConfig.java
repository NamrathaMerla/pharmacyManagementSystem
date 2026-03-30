package com.capg.pharma.notificationservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/*
 * CorsConfig Class
 *
 * Allows the Swagger UI (hosted on auth-service port 9091) to fetch
 * this service's OpenAPI spec from the browser without CORS errors.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Configuration
public class CorsConfig {

    /* Method: corsConfigurer
     * Description: Permits cross-origin requests from any localhost port.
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
