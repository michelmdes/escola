package dojo.escola.api.controller;

import dojo.escola.api.dto.ApiErrorResponse;
import dojo.escola.api.dto.NotaRequest;
import dojo.escola.domain.Nota;
import dojo.escola.service.EscolaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/notas")
@Tag(name = "Notas", description = "Registro e consulta de notas")
public class NotaController {

    private final EscolaService service;

    public NotaController(EscolaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar notas", description = "Retorna todas as notas registradas.")
    @ApiResponse(responseCode = "200", description = "Lista de notas",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Nota.class))))
    public List<Nota> listar() {
        return service.listarNotas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar nota", description = "Retorna uma nota pelo ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nota encontrada",
                    content = @Content(schema = @Schema(implementation = Nota.class))),
            @ApiResponse(responseCode = "404", description = "Nota não encontrada")
    })
    public Nota buscar(
            @Parameter(description = "ID da nota", example = "1") @PathVariable long id
    ) {
        return service.buscarNota(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar nota", description = "Registra uma nota para um aluno em uma matéria.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Nota registrada",
                    content = @Content(schema = @Schema(implementation = Nota.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos, aluno ou matéria inexistente",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public Nota registrar(@RequestBody NotaRequest request) {
        return service.registrarNota(new Nota(request.alunoId(), request.materiaId(), request.valor()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar nota", description = "Atualiza os dados de uma nota existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Nota atualizada",
                    content = @Content(schema = @Schema(implementation = Nota.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos, aluno ou matéria inexistente",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Nota não encontrada")
    })
    public Nota atualizar(
            @Parameter(description = "ID da nota", example = "1") @PathVariable long id,
            @RequestBody NotaRequest request
    ) {
        return service.atualizarNota(
                id,
                new Nota(request.alunoId(), request.materiaId(), request.valor())
        ).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir nota", description = "Remove uma nota registrada.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Nota excluída"),
            @ApiResponse(responseCode = "404", description = "Nota não encontrada")
    })
    public void excluir(
            @Parameter(description = "ID da nota", example = "1") @PathVariable long id
    ) {
        if (!service.excluirNota(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
