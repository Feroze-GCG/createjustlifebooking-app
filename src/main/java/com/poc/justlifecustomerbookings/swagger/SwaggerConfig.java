package com.poc.justlifecustomerbookings.swagger;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Cleaning Service Booking API",
                version = "1.0.0",
                description = "API for booking cleaning services with professionals",
                contact = @Contact(
                        name = "API Support",
                        email = "support@justlife.com",
                        url = "https://www.justlife.com"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                )
        ),
        servers = {
                @Server(
                        url = "http://localhost:8080",
                        description = "Local Development Server"
                )
        }
)
public class SwaggerConfig {
    // Configuration is done through annotations above
}