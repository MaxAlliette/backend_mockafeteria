package cl.duoc.usuarios.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI usuariosOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Usuarios - Mokafetería")
                        .description("Microservicio para gestionar los usuarios (CRUD) de la tienda Mokafetería.")
                        .version("v1"))
                .addServersItem(new Server()
                        .url("http://localhost:8082")
                        .description("Servidor local"));
    }
}
