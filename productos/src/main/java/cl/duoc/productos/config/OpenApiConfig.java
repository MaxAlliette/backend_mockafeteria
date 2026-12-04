package cl.duoc.productos.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/** Documentacion Swagger: http://localhost:8082/swagger-ui.html  (boton "Authorize" para pegar el JWT). */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API de Productos - Mokafeteria",
        version = "v1",
        description = "Microservicio de productos y categorias. Lectura publica; escritura solo con rol ADMIN."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
