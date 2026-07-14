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

    @Test
    void atualizaEExcluiEntidades() {
        Professor professor = service.cadastrarProfessor(new Professor("Ana", "ana@escola.com", "Matemática"));
        Aluno aluno = service.cadastrarAluno(new Aluno("João", "joao@escola.com", "2026003"));
        Materia materia = service.cadastrarMateria(new Materia("Álgebra", 80, professor.getId()));
        Nota nota = service.registrarNota(new Nota(aluno.getId(), materia.getId(), 7.0));

        Professor professorAtualizado = service.atualizarProfessor(
                professor.getId(),
                new Professor("Ana Silva", "ana.silva@escola.com", "Física")
        ).orElseThrow();
        assertEquals("Ana Silva", professorAtualizado.getNome());
        assertEquals("Física", professorAtualizado.getEspecialidade());

        Aluno alunoAtualizado = service.atualizarAluno(
                aluno.getId(),
                new Aluno("João Pedro", "joao.pedro@escola.com", "2026003")
        ).orElseThrow();
        assertEquals("João Pedro", alunoAtualizado.getNome());

        Materia materiaAtualizada = service.atualizarMateria(
                materia.getId(),
                new Materia("Geometria", 60, professor.getId())
        ).orElseThrow();
        assertEquals("Geometria", materiaAtualizada.getNome());
        assertEquals(60, materiaAtualizada.getCargaHoraria());

        Nota notaAtualizada = service.atualizarNota(
                nota.getId(),
                new Nota(aluno.getId(), materia.getId(), 9.5)
        ).orElseThrow();
        assertEquals(9.5, notaAtualizada.getValor(), 0.001);

        assertTrue(service.excluirNota(nota.getId()));
        assertTrue(service.excluirMateria(materia.getId()));
        assertTrue(service.excluirAluno(aluno.getId()));
        assertTrue(service.excluirProfessor(professor.getId()));
        assertTrue(service.buscarProfessor(professor.getId()).isEmpty());
    }

    @Test
    void rejeitaExclusaoComDependencias() {
        Professor professor = service.cadastrarProfessor(new Professor("Bruno", "bruno@escola.com", "História"));
        Aluno aluno = service.cadastrarAluno(new Aluno("Carla", "carla@escola.com", "2026004"));
        Materia materia = service.cadastrarMateria(new Materia("História", 40, professor.getId()));
        service.registrarNota(new Nota(aluno.getId(), materia.getId(), 8.0));

        EscolaException professorException = assertThrows(EscolaException.class,
                () -> service.excluirProfessor(professor.getId()));
        assertTrue(professorException.getMessage().contains("matérias vinculadas"));

        EscolaException alunoException = assertThrows(EscolaException.class,
                () -> service.excluirAluno(aluno.getId()));
        assertTrue(alunoException.getMessage().contains("notas registradas"));

        EscolaException materiaException = assertThrows(EscolaException.class,
                () -> service.excluirMateria(materia.getId()));
        assertTrue(materiaException.getMessage().contains("notas registradas"));
    }
}
