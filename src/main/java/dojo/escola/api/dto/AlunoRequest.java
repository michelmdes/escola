package dojo.escola.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro de aluno")
public record AlunoRequest(
        @Schema(description = "Nome completo", example = "João Souza", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,
        @Schema(description = "E-mail do aluno", example = "joao@escola.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,
        @Schema(description = "Matrícula única", example = "2026001", requiredMode = Schema.RequiredMode.REQUIRED)
        String matricula,
        @Schema(description = "CEP para enriquecimento de endereço via ViaCEP", example = "01310100")
        String cep
) {
}
