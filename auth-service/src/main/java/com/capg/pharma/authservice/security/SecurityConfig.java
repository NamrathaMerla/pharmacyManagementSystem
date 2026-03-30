package com.capg.pharma.authservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/*
 * SecurityConfig Class
 *
 * Spring Security configuration for the Auth Service.
 * CSRF is disabled — this is a stateless REST API consumed by the gateway
 * and SPA clients. CSRF only matters for browser form submissions with
 * session cookies, which this service does not use.
 * Sessions are stateless — no HttpSession is ever created.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    /* Method: SecurityConfig (constructor)
     * Description: Injects the JWT authentication filter.
     * @param jwtAuthFilter - the filter that validates Bearer tokens on each request
     */
    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    /* Method: passwordEncoder
     * Description: Provides a BCrypt password encoder bean used for hashing
     *              user passwords before storing them in the database.
     * @return BCryptPasswordEncoder with default strength (10 rounds)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /* Method: filterChain
     * Description: Configures the HTTP security filter chain.
     *              Public endpoints: POST /api/auth/signup, POST /api/auth/login,
     *              Swagger UI and OpenAPI spec paths.
     *              All other endpoints require a valid JWT.
     * @param http - the HttpSecurity builder
     * @return the configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST, "/api/auth/signup", "/api/auth/login").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
