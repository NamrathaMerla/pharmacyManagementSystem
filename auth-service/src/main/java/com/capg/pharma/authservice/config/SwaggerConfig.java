package com.capg.pharma.authservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 config for the Auth Service.
 *
 * The server URL points to the gateway (port 8888) so every "Try it out"
 * call in Swagger goes through the gateway — just like a real client would.
 * Auth endpoints are public so no JWT is needed here.
 */
@Configuration
public class SwaggerConfig {

    /**
     * Builds the OpenAPI definition with gateway as the base server.
     * Also registers the Bearer token scheme so you can paste your JWT
     * into the Authorize dialog and test protected endpoints.
     */
    @Bean
    public OpenAPI authServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Auth Service API")
                        .description("User registration and login. Get your JWT here, then use it everywhere else.")
                        .version("1.0.0"))
                // All requests go through the gateway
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
