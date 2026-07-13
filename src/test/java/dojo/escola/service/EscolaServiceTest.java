package dojo.escola.service;

import dojo.escola.domain.Aluno;
import dojo.escola.domain.Materia;
import dojo.escola.domain.Nota;
import dojo.escola.domain.Professor;
import dojo.escola.external.ViaCepClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
class EscolaServiceTest {

    @Autowired
    private EscolaService service;

    @MockBean
    private ViaCepClient viaCepClient;

    @Test
    void cadastraProfessorAlunoMateriaENota() {
        when(viaCepClient.buscarPorCep(anyString())).thenReturn(Optional.of(
                new ViaCepClient.Endereco("01310-100", "Av. Paulista", "", "Bela Vista", "São Paulo", "SP", false)
        ));

        Professor professor = service.cadastrarProfessor(new Professor("Ana", "ana@escola.com", "Matemática"));
        Aluno aluno = service.cadastrarAluno(new Aluno("João", "joao@escola.com", "2026001", "01310-100", null, null, null));
        Materia materia = service.cadastrarMateria(new Materia("Álgebra", 80, professor.getId()));
        service.registrarNota(new Nota(aluno.getId(), materia.getId(), 7.0));
        service.registrarNota(new Nota(aluno.getId(), materia.getId(), 9.0));

        assertEquals(8.0, service.calcularMediaDoAluno(aluno.getId()), 0.001);
        assertEquals("Av. Paulista", service.buscarAluno(aluno.getId()).orElseThrow().getLogradouro());
    }

    @Test
    void rejeitaMateriaSemProfessor() {
        EscolaException exception = assertThrows(EscolaException.class,
                () -> service.cadastrarMateria(new Materia("Física", 60, 999L)));
        assertTrue(exception.getMessage().contains("Professor não encontrado"));
    }

    @Test
    void rejeitaMediaSemNotas() {
        Aluno aluno = service.cadastrarAluno(new Aluno("Maria", "maria@escola.com", "2026002"));
        EscolaException exception = assertThrows(EscolaException.class,
                () -> service.calcularMediaDoAluno(aluno.getId()));
        assertTrue(exception.getMessage().contains("não possui notas"));
    }
}
