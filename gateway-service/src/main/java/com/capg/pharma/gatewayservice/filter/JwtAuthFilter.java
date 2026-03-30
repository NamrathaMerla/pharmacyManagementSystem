package com.capg.pharma.gatewayservice.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.List;

/*
 * JwtAuthFilter Class
 *
 * Spring Cloud Gateway filter that validates JWT tokens on incoming requests.
 * Applied to all routes except public auth endpoints.
 * On successful validation, extracts the user's email and roles from the token
 * and forwards them as X-Auth-User and X-Auth-Roles headers to downstream services.
 * Returns 401 Unauthorized if the token is missing, malformed, or expired.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Component
public class JwtAuthFilter extends AbstractGatewayFilterFactory<JwtAuthFilter.Config> {

    @Value("${jwt.secret}")
    private String secret;

    /* Routes that bypass JWT validation (public endpoints) */
    private static final List<String> OPEN_PATHS = List.of(
            "/api/auth/login",
            "/api/auth/signup",
            "/api/auth/validate"
    );

    /* Method: JwtAuthFilter (constructor)
     * Description: Registers the Config class with the parent factory.
     */
    public JwtAuthFilter() {
        super(Config.class);
    }

    /* Method: apply
     * Description: Applies the JWT validation logic to the gateway filter chain.
     *              Skips validation for open paths. For all other requests,
     *              extracts the Authorization: Bearer <token> header, validates
     *              the JWT, then mutates the request to add identity headers.
     * @param config - filter configuration (reserved for future use)
     * @return a GatewayFilter that enforces JWT authentication
     */
    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getURI().getPath();

            // Allow public endpoints through without a token
            if (OPEN_PATHS.stream().anyMatch(path::startsWith)) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            try {
                Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(key)
                        .build()
                        .parseClaimsJws(authHeader.substring(7))
                        .getBody();

                // Propagate user identity to downstream services via custom headers
                var mutated = exchange.mutate().request(r -> r
                        .header("X-Auth-User", claims.getSubject())
                        .header("X-Auth-Roles", String.valueOf(claims.get("roles")))
                ).build();
                return chain.filter(mutated);
            } catch (Exception e) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }
        };
    }

    /*
     * Config Class
     *
     * Empty configuration class for the filter factory.
     * Reserved for future per-route configuration options.
     *
     * Created By: Namratha
     * Date: 30-03-2026
     */
    public static class Config {}
}
