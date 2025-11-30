package co.com.bancolombia.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bankingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Gestión de Cuentas Bancarias Reactivo")
                        .description("API REST reactiva para gestión de cuentas bancarias y transacciones implementada con Spring WebFlux y Clean Architecture")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("dev@bancolombia.com.co")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Servidor de Desarrollo")
                ));
    }
}
