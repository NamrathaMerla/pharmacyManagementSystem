package com.capg.pharma.notificationservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 config for the Notification Service.
 *
 * This service is mostly driven by RabbitMQ, but it also has an HTTP
 * endpoint for direct notification delivery. Calls go through the gateway.
 */
@Configuration
public class SwaggerConfig {

    /**
     * Builds the OpenAPI definition. Most notifications come in via RabbitMQ,
     * but you can also trigger one directly through this endpoint.
     */
    @Bean
    public OpenAPI notificationServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Notification Service API")
                        .description("Async notification delivery via RabbitMQ. Also supports direct HTTP trigger.")
                        .version("1.0.0"))
                .addServersItem(new Server().url("http://localhost:8888").description("API Gateway"));
    }
}
