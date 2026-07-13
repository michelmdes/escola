package dojo.escola.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro de matéria")
public record MateriaRequest(
        @Schema(description = "Nome da disciplina", example = "Álgebra", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,
        @Schema(description = "Carga horária em horas", example = "80", requiredMode = Schema.RequiredMode.REQUIRED)
        int cargaHoraria,
        @Schema(description = "ID do professor responsável", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        long professorId
) {
}
