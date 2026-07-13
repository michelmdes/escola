package dojo.escola.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta de erro da API")
public record ApiErrorResponse(
        @Schema(description = "Mensagem descritiva do erro", example = "Aluno não encontrado: 1")
        String erro
) {
}
