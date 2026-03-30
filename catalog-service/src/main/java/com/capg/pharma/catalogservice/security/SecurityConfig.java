package com.capg.pharma.catalogservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration for the Catalog Service.
 *
 * <p>CSRF is disabled — this is a stateless REST API behind the gateway.
 * Sessions are stateless. JWT filter validates tokens on all requests.
 * Public GET endpoints for medicine browsing are permitted without authentication.</p>
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    /**
     * Constructs SecurityConfig with the JWT filter.
     *
     * @param jwtAuthFilter the JWT validation filter
     */
    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    /**
     * Configures the HTTP security filter chain.
     *
     * <p>Public (no token needed): GET medicines for browsing, Swagger docs.
     * Everything else — including prescription endpoints — requires a valid JWT.
     * Make sure you're calling through the gateway (port 8888) so the JWT
     * gets validated and the X-Auth-User header gets injected.</p>
     *
     * @param http the {@link HttpSecurity} builder
     * @return the configured {@link SecurityFilterChain}
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                // Anyone can browse medicines without logging in
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/catalog/medicines/**").permitAll()
                // Swagger docs are public
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                // Everything else (prescriptions, admin writes) needs a JWT
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
