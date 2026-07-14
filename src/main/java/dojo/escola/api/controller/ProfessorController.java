package dojo.escola.api.controller;

import dojo.escola.api.dto.ApiErrorResponse;
import dojo.escola.api.dto.ProfessorRequest;
import dojo.escola.domain.Professor;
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
@RequestMapping("/professores")
@Tag(name = "Professores", description = "Cadastro e consulta de professores")
public class ProfessorController {

    private final EscolaService service;

    public ProfessorController(EscolaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar professores", description = "Retorna todos os professores ordenados por nome.")
    @ApiResponse(responseCode = "200", description = "Lista de professores",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Professor.class))))
    public List<Professor> listar() {
        return service.listarProfessores();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar professor", description = "Retorna um professor pelo ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Professor encontrado",
                    content = @Content(schema = @Schema(implementation = Professor.class))),
            @ApiResponse(responseCode = "404", description = "Professor não encontrado")
    })
    public Professor buscar(
            @Parameter(description = "ID do professor", example = "1") @PathVariable long id
    ) {
        return service.buscarProfessor(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar professor", description = "Cria um novo professor.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Professor cadastrado",
                    content = @Content(schema = @Schema(implementation = Professor.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public Professor cadastrar(@RequestBody ProfessorRequest request) {
        return service.cadastrarProfessor(
                new Professor(request.nome(), request.email(), request.especialidade())
        );
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar professor", description = "Atualiza os dados de um professor existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Professor atualizado",
                    content = @Content(schema = @Schema(implementation = Professor.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Professor não encontrado")
    })
    public Professor atualizar(
            @Parameter(description = "ID do professor", example = "1") @PathVariable long id,
            @RequestBody ProfessorRequest request
    ) {
        return service.atualizarProfessor(
                id,
                new Professor(request.nome(), request.email(), request.especialidade())
        ).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir professor", description = "Remove um professor sem matérias vinculadas.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Professor excluído"),
            @ApiResponse(responseCode = "400", description = "Professor possui matérias vinculadas",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Professor não encontrado")
    })
    public void excluir(
            @Parameter(description = "ID do professor", example = "1") @PathVariable long id
    ) {
        if (!service.excluirProfessor(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
