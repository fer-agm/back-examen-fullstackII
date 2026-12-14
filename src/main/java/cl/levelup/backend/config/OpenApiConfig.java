package cl.levelup.backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/** Documentación Swagger: http://localhost:8080/swagger-ui.html  (botón "Authorize" para pegar el JWT). */
@OpenAPIDefinition(info = @Info(
        title = "Level-Up Gamer API",
        version = "v1",
        description = "API REST de la tienda Level-Up Gamer: catálogo, usuarios con roles (ADMIN, VENDEDOR, CLIENTE), checkout y boletas."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@org.springframework.context.annotation.Configuration
public class OpenApiConfig {
}
