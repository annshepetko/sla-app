package com.test.sla.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "SLA Management API",
        version = "1.0",
        description = "API for managing support tickets and monitoring SLA compliance."
    )
)
public class OpenApiConfig {
}
