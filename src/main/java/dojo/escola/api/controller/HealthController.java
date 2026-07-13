package dojo.escola.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Tag(name = "Health", description = "Verificação de disponibilidade da API")
public class HealthController {

    @GetMapping("/health")
    @Operation(summary = "Status da aplicação", description = "Retorna o status operacional da API.")
    @ApiResponse(responseCode = "200", description = "API disponível")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}
