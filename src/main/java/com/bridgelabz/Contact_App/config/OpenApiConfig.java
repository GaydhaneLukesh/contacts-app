package com.bridgelabz.Contact_App.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI contactsAppOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Contacts App API")
                        .description("REST API for managing contacts — CRUD operations with validation and centralized error handling")
                        .version("v1.0")
                        .contact(new Contact()
                                .name("BridgeLabz")
                                .email("support@bridgelabz.com")));
    }
}