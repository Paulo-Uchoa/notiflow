package com.paulouchoa.notiflow.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Notiflow API",
        version = "0.1.0",
        description = "Event-driven notification service: submit notifications and track their "
                + "asynchronous delivery across channels, with retries and a dead-letter queue.",
        contact = @Contact(name = "Paulo Uchoa")))
public class OpenApiConfig {
}
