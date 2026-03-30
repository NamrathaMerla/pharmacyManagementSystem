package com.capg.pharma.adminservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 config for the Admin Service.
 *
 * All endpoints here require an ADMIN role JWT. Calls go through the
 * gateway so the role check happens at both the gateway and service level.
 */
@Configuration
public class SwaggerConfig {

    /**
     * Builds the OpenAPI definition. You'll need an ADMIN token to use
     * any of these endpoints — paste it in the Authorize dialog first.
     */
    @Bean
    public OpenAPI adminServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Admin Service API")
                        .description("Dashboard, medicine management, prescription review, and order management. ADMIN role required.")
                        .version("1.0.0"))
                .addServersItem(new Server().url("http://localhost:8888").description("API Gateway"))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Paste your ADMIN JWT token here (without the 'Bearer ' prefix)")));
    }
}
