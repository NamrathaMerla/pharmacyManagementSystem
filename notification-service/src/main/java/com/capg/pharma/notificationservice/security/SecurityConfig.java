package com.capg.pharma.notificationservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/*
 * SecurityConfig Class
 *
 * Spring Security configuration for the Notification Service.
 * CSRF disabled. All endpoints are permitted — this service is internal
 * and primarily receives messages via RabbitMQ. The HTTP endpoint is
 * accessible from within the service mesh only.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Configuration
public class SecurityConfig {

    /* Method: filterChain
     * Description: Configures the HTTP security filter chain.
     *              All requests are permitted since this service is internal.
     *              CSRF is disabled and sessions are stateless.
     * @param http - the HttpSecurity builder
     * @return the configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a.anyRequest().permitAll());
        return http.build();
    }
}
