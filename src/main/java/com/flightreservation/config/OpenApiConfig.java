package com.flightreservation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI flightReservationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Flight Reservation API")
                        .description("REST API for searching flights and managing flight reservations.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Flight Reservation API")))
                .components(new Components()
                        .addSecuritySchemes("basicAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")
                                        .description("Admin email and password")));
    }
}