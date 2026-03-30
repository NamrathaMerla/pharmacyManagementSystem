package com.capg.pharma.orderservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 config for the Order Service.
 *
 * All "Try it out" calls go through the gateway (port 8888).
 * The gateway validates your JWT and injects the X-Auth-User header
 * before the request reaches the order service.
 */
@Configuration
public class SwaggerConfig {

    /**
     * Builds the OpenAPI definition with the gateway as the base URL.
     * Place an order, check status, view revenue — all through port 8888.
     */
    @Bean
    public OpenAPI orderServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Order Service API")
                        .description("Place orders, track their status, and view revenue reports.")
                        .version("1.0.0"))
                .addServersItem(new Server().url("http://localhost:8888").description("API Gateway"))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Paste your JWT token here (without the 'Bearer ' prefix)")));
    }
}
