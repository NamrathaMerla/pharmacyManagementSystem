package com.capg.pharma.catalogservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 config for the Catalog Service.
 *
 * Routes all "Try it out" calls through the gateway on port 8888.
 * This means your JWT gets validated by the gateway before hitting
 * the catalog service — exactly how it works in production.
 */
@Configuration
public class SwaggerConfig {

    /**
     * Builds the OpenAPI definition. The gateway server entry means
     * Swagger sends requests to localhost:8888/api/catalog/... instead
     * of directly to port 9092. Remember to authorize with your JWT first.
     */
    @Bean
    public OpenAPI catalogServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Catalog Service API")
                        .description("Browse medicines, manage categories, and handle prescription uploads.")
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
