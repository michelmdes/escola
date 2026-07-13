package dojo.escola.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI escolaOpenApi(@Value("${server.port:8080}") int port) {
        return new OpenAPI()
                .info(new Info()
                        .title("Escola API")
                        .description("API REST para cadastro escolar: professores, alunos, matérias e notas.")
                        .version("1.0.0")
                        .contact(new Contact().name("Dojo Escola")))
                .servers(List.of(
                        new Server().url("http://localhost:" + port).description("Ambiente local")
                ));
    }
}
