package pe.edu.vallegrande.vgmsgestionacademica.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI / Swagger UI configuration.
 * Only responsible for describing the API metadata and the active server URL.
 * CORS configuration lives in {@link WebMvcConfig}.
 */
@Configuration
public class OpenApiConfig {

    @Value("${app.server-url:http://localhost:8080}")
    private String serverUrl;

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Gestión Académica - Team 03")
                        .description("Backend para el sistema de gestión académica 20973. BD: GestionAcademica (SQL Server).")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Team 03")))
                .servers(List.of(new Server()
                        .url(serverUrl)
                        .description("Servidor activo")));
    }
}
