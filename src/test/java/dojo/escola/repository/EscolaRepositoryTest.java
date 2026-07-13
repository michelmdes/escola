package dojo.escola.repository;

import dojo.escola.domain.Aluno;
import dojo.escola.domain.Materia;
import dojo.escola.domain.Nota;
import dojo.escola.domain.Professor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
class EscolaRepositoryTest {

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private MateriaRepository materiaRepository;

    @Autowired
    private NotaRepository notaRepository;

    @Test
    void cadastraEListaProfessores() {
        Professor salvo = professorRepository.save(new Professor("Ana", "ana@escola.com", "Matemática"));

        assertNotNull(salvo.getId());
        assertEquals(1, professorRepository.findAll().size());
        assertEquals("Ana", professorRepository.findById(salvo.getId()).orElseThrow().getNome());
    }

    @Test
    void cadastraAlunoMateriaENota() {
        Professor professor = professorRepository.save(new Professor("Carlos", "carlos@escola.com", "História"));
        Aluno aluno = alunoRepository.save(new Aluno("João", "joao@escola.com", "2026001"));
        Materia materia = materiaRepository.save(new Materia("Geografia", 60, professor.getId()));
        Nota nota = notaRepository.save(new Nota(aluno.getId(), materia.getId(), 8.5));

        assertEquals(1, notaRepository.findByAlunoIdOrderById(aluno.getId()).size());
        assertEquals(8.5, nota.getValor(), 0.001);
    }

    @Test
    void persisteEnderecoDoAluno() {
        Aluno aluno = alunoRepository.save(new Aluno(
                "Maria", "maria@escola.com", "2026002", "01310-100", "Av. Paulista", "São Paulo", "SP"
        ));

        Aluno encontrado = alunoRepository.findById(aluno.getId()).orElseThrow();
        assertEquals("Av. Paulista", encontrado.getLogradouro());
        assertEquals("SP", encontrado.getUf());
    }
}
