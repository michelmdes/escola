package dojo.escola.api.controller;

import dojo.escola.api.dto.ApiErrorResponse;
import dojo.escola.api.dto.MateriaRequest;
import dojo.escola.domain.Materia;
import dojo.escola.service.EscolaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
}
