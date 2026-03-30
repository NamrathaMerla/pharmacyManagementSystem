package com.capg.pharma.gatewayservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * GatewayApplication Class
 *
 * Entry point for the API Gateway service.
 * The gateway is the single entry point for all client requests. It:
 * - Validates JWT tokens on protected routes via JwtAuthFilter
 * - Routes requests to downstream microservices using Eureka service discovery
 * - Injects X-Auth-User and X-Auth-Roles headers for downstream services
 * - Propagates distributed trace headers for Zipkin
 * - Hosts the aggregated Swagger UI at /swagger-ui.html
 * Runs on port 8888.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@SpringBootApplication
public class GatewayApplication {

    /* Method: main
     * Description: Bootstraps the Spring Cloud Gateway application.
     * @param args - command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
