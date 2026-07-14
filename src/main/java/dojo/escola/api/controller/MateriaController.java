package dojo.escola.api.controller;

import dojo.escola.api.dto.ApiErrorResponse;
import dojo.escola.api.dto.MateriaRequest;
import dojo.escola.domain.Materia;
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
@RequestMapping("/materias")
@Tag(name = "Matérias", description = "Cadastro e consulta de matérias")
public class MateriaController {

    private final EscolaService service;

    public MateriaController(EscolaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar matérias", description = "Retorna todas as matérias ordenadas por nome.")
    @ApiResponse(responseCode = "200", description = "Lista de matérias",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Materia.class))))
    public List<Materia> listar() {
        return service.listarMaterias();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar matéria", description = "Retorna uma matéria pelo ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matéria encontrada",
                    content = @Content(schema = @Schema(implementation = Materia.class))),
            @ApiResponse(responseCode = "404", description = "Matéria não encontrada")
    })
    public Materia buscar(
            @Parameter(description = "ID da matéria", example = "1") @PathVariable long id
    ) {
        return service.buscarMateria(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar matéria", description = "Cria uma nova matéria vinculada a um professor.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Matéria cadastrada",
                    content = @Content(schema = @Schema(implementation = Materia.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou professor inexistente",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public Materia cadastrar(@RequestBody MateriaRequest request) {
        return service.cadastrarMateria(
                new Materia(request.nome(), request.cargaHoraria(), request.professorId())
        );
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar matéria", description = "Atualiza os dados de uma matéria existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matéria atualizada",
                    content = @Content(schema = @Schema(implementation = Materia.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou professor inexistente",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Matéria não encontrada")
    })
    public Materia atualizar(
            @Parameter(description = "ID da matéria", example = "1") @PathVariable long id,
            @RequestBody MateriaRequest request
    ) {
        return service.atualizarMateria(
                id,
                new Materia(request.nome(), request.cargaHoraria(), request.professorId())
        ).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir matéria", description = "Remove uma matéria sem notas registradas.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Matéria excluída"),
            @ApiResponse(responseCode = "400", description = "Matéria possui notas registradas",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Matéria não encontrada")
    })
    public void excluir(
            @Parameter(description = "ID da matéria", example = "1") @PathVariable long id
    ) {
        if (!service.excluirMateria(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
