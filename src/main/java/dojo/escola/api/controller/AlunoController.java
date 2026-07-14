package dojo.escola.api.controller;

import dojo.escola.api.dto.AlunoRequest;
import dojo.escola.api.dto.ApiErrorResponse;
import dojo.escola.api.dto.MediaResponse;
import dojo.escola.domain.Aluno;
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
@RequestMapping("/alunos")
@Tag(name = "Alunos", description = "Cadastro, consulta e desempenho de alunos")
public class AlunoController {

    private final EscolaService service;

    public AlunoController(EscolaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar alunos", description = "Retorna todos os alunos ordenados por nome.")
    @ApiResponse(responseCode = "200", description = "Lista de alunos",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = Aluno.class))))
    public List<Aluno> listar() {
        return service.listarAlunos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar aluno", description = "Retorna um aluno pelo ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluno encontrado",
                    content = @Content(schema = @Schema(implementation = Aluno.class))),
            @ApiResponse(responseCode = "404", description = "Aluno não encontrado")
    })
    public Aluno buscar(
            @Parameter(description = "ID do aluno", example = "1") @PathVariable long id
    ) {
        return service.buscarAluno(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar aluno", description = "Cria um novo aluno. Se informado, o CEP é enriquecido via ViaCEP.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Aluno cadastrado",
                    content = @Content(schema = @Schema(implementation = Aluno.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public Aluno cadastrar(@RequestBody AlunoRequest request) {
        return service.cadastrarAluno(
                new Aluno(request.nome(), request.email(), request.matricula(), request.cep(), null, null, null)
        );
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar aluno", description = "Atualiza os dados de um aluno. Se informado, o CEP é enriquecido via ViaCEP.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluno atualizado",
                    content = @Content(schema = @Schema(implementation = Aluno.class))),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Aluno não encontrado")
    })
    public Aluno atualizar(
            @Parameter(description = "ID do aluno", example = "1") @PathVariable long id,
            @RequestBody AlunoRequest request
    ) {
        return service.atualizarAluno(
                id,
                new Aluno(request.nome(), request.email(), request.matricula(), request.cep(), null, null, null)
        ).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir aluno", description = "Remove um aluno sem notas registradas.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Aluno excluído"),
            @ApiResponse(responseCode = "400", description = "Aluno possui notas registradas",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Aluno não encontrado")
    })
    public void excluir(
            @Parameter(description = "ID do aluno", example = "1") @PathVariable long id
    ) {
        if (!service.excluirAluno(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{id}/notas")
    @Operation(summary = "Listar notas do aluno", description = "Retorna todas as notas registradas para o aluno.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notas do aluno",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = Nota.class)))),
            @ApiResponse(responseCode = "400", description = "Aluno não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public List<Nota> listarNotas(
            @Parameter(description = "ID do aluno", example = "1") @PathVariable long id
    ) {
        return service.listarNotasDoAluno(id);
    }

    @GetMapping("/{id}/media")
    @Operation(summary = "Calcular média do aluno", description = "Calcula a média aritmética das notas do aluno.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Média calculada",
                    content = @Content(schema = @Schema(implementation = MediaResponse.class))),
            @ApiResponse(responseCode = "400", description = "Aluno inexistente ou sem notas",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public MediaResponse calcularMedia(
            @Parameter(description = "ID do aluno", example = "1") @PathVariable long id
    ) {
        double media = service.calcularMediaDoAluno(id);
        return new MediaResponse(id, media);
    }
}
