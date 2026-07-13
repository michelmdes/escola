package dojo.escola.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastro de professor")
public record ProfessorRequest(
        @Schema(description = "Nome completo", example = "Ana Silva", requiredMode = Schema.RequiredMode.REQUIRED)
        String nome,
        @Schema(description = "E-mail institucional", example = "ana@escola.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,
        @Schema(description = "Área de especialização", example = "Matemática")
        String especialidade
) {
}
