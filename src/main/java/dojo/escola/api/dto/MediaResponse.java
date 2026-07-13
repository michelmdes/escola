package dojo.escola.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Média aritmética das notas do aluno")
public record MediaResponse(
        @Schema(description = "ID do aluno", example = "1")
        long alunoId,
        @Schema(description = "Média calculada", example = "8.0")
        double media
) {
}
