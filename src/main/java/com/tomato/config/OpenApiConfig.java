package com.tomato.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tomato Delivery API")
                        .description("""
                                Real-time food delivery backend built with Spring Boot 3.2.
                                
                                ## Authentication
                                Use `POST /api/auth/register` to create an account, then `POST /api/auth/login` to get a JWT token.
                                Click **Authorize** and enter `Bearer <token>` to authenticate.
                                
                                ## Roles
                                - **CUSTOMER** — place orders, track delivery
                                - **RESTAURANT** — manage incoming orders
                                - **RIDER** — update location, accept/decline offers
                                - **ADMIN** — access eval/admin endpoints
                                """)
                        .version("1.0.0")
                        .contact(new Contact().name("Tomato Team").email("dev@tomato.com"))
                        .license(new License().name("MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
