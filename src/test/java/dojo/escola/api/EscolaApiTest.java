package dojo.escola.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import dojo.escola.external.ViaCepClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EscolaApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ViaCepClient viaCepClient;

    @Test
    void healthRetornaOk() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void fluxoCompletoViaApi() throws Exception {
        when(viaCepClient.buscarPorCep(anyString())).thenReturn(Optional.empty());

        String professorResponse = mockMvc.perform(post("/professores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Ana","email":"ana@escola.com","especialidade":"Matemática"}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long professorId = objectMapper.readTree(professorResponse).get("id").asLong();

        String alunoResponse = mockMvc.perform(post("/alunos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"João","email":"joao@escola.com","matricula":"2026001"}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long alunoId = objectMapper.readTree(alunoResponse).get("id").asLong();

        String materiaResponse = mockMvc.perform(post("/materias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Álgebra","cargaHoraria":80,"professorId":%d}
                                """.formatted(professorId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long materiaId = objectMapper.readTree(materiaResponse).get("id").asLong();

        mockMvc.perform(post("/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"alunoId":%d,"materiaId":%d,"valor":8.0}
                                """.formatted(alunoId, materiaId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/alunos/{id}/media", alunoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.media").value(8.0));
    }

    @Test
    void atualizaEExcluiViaApi() throws Exception {
        when(viaCepClient.buscarPorCep(anyString())).thenReturn(Optional.empty());

        String professorResponse = mockMvc.perform(post("/professores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Ana","email":"ana2@escola.com","especialidade":"Matemática"}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long professorId = objectMapper.readTree(professorResponse).get("id").asLong();

        String alunoResponse = mockMvc.perform(post("/alunos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"João","email":"joao2@escola.com","matricula":"2026010"}
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long alunoId = objectMapper.readTree(alunoResponse).get("id").asLong();

        String materiaResponse = mockMvc.perform(post("/materias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Álgebra","cargaHoraria":80,"professorId":%d}
                                """.formatted(professorId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long materiaId = objectMapper.readTree(materiaResponse).get("id").asLong();

        String notaResponse = mockMvc.perform(post("/notas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"alunoId":%d,"materiaId":%d,"valor":8.0}
                                """.formatted(alunoId, materiaId)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long notaId = objectMapper.readTree(notaResponse).get("id").asLong();

        mockMvc.perform(put("/professores/{id}", professorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Ana Silva","email":"ana2@escola.com","especialidade":"Física"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Silva"))
                .andExpect(jsonPath("$.especialidade").value("Física"));

        mockMvc.perform(put("/alunos/{id}", alunoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"João Pedro","email":"joao2@escola.com","matricula":"2026010"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Pedro"));

        mockMvc.perform(put("/materias/{id}", materiaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Geometria","cargaHoraria":60,"professorId":%d}
                                """.formatted(professorId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Geometria"))
                .andExpect(jsonPath("$.cargaHoraria").value(60));

        mockMvc.perform(put("/notas/{id}", notaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"alunoId":%d,"materiaId":%d,"valor":9.5}
                                """.formatted(alunoId, materiaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(9.5));

        mockMvc.perform(delete("/notas/{id}", notaId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/materias/{id}", materiaId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/alunos/{id}", alunoId))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/professores/{id}", professorId))
                .andExpect(status().isNoContent());
    }
}
