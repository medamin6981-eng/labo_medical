package com.labo.common;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Documentation Swagger : http://localhost:8080/swagger-ui.html
 * Bouton « Authorize » : coller le jeton obtenu par POST /api/auth/login.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "API – Laboratoire d'analyses médicales (ENSPD)", version = "1.0",
                description = "Back-end Spring Boot : modules M1 à M10, règles de gestion RG1 à RG12."),
        security = @SecurityRequirement(name = "jwt"))
@SecurityScheme(name = "jwt", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
