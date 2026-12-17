package com.alumni.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Alumni Network Portal API",
                version = "v1",
                description = " REST API for User, Profile, Event, Job, Mentorship, and Notification Management. "
                        + "Errors are returned using RFC 9457 ProblemDetail with timestamp, correlationId, and field-level validation errors.",
                contact = @Contact(name = "Alumni Network Portal Team")
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local Development Server")
        }
)
public class OpenApiConfig {
}
