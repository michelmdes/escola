package dojo.escola.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para registro de nota")
public record NotaRequest(
        @Schema(description = "ID do aluno", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        long alunoId,
        @Schema(description = "ID da matéria", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        long materiaId,
        @Schema(description = "Valor da nota (0 a 10)", example = "8.5", requiredMode = Schema.RequiredMode.REQUIRED)
        double valor
) {
}
