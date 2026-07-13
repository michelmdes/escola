package dojo.escola.service;

import dojo.escola.domain.Aluno;
import dojo.escola.domain.Materia;
import dojo.escola.domain.Nota;
import dojo.escola.domain.Professor;
import dojo.escola.external.ViaCepClient;
import dojo.escola.repository.AlunoRepository;
import dojo.escola.repository.MateriaRepository;
import dojo.escola.repository.NotaRepository;
import dojo.escola.repository.ProfessorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class EscolaService {

    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;
    private final MateriaRepository materiaRepository;
    private final NotaRepository notaRepository;
    private final ViaCepClient viaCepClient;

    public EscolaService(
            ProfessorRepository professorRepository,
            AlunoRepository alunoRepository,
            MateriaRepository materiaRepository,
            NotaRepository notaRepository,
            ViaCepClient viaCepClient
    ) {
        this.professorRepository = professorRepository;
        this.alunoRepository = alunoRepository;
        this.materiaRepository = materiaRepository;
        this.notaRepository = notaRepository;
        this.viaCepClient = viaCepClient;
    }

    @Transactional
    public Professor cadastrarProfessor(Professor professor) {
        return professorRepository.save(professor);
    }

    public List<Professor> listarProfessores() {
        return professorRepository.findAll(Sort.by("nome"));
    }

    public Optional<Professor> buscarProfessor(long id) {
        return professorRepository.findById(id);
    }

    @Transactional
    public Aluno cadastrarAluno(Aluno aluno) {
        if (aluno.getCep() != null && !aluno.getCep().isBlank()) {
            aluno = enriquecerEndereco(aluno);
        }
        return alunoRepository.save(aluno);
    }

    public List<Aluno> listarAlunos() {
        return alunoRepository.findAll(Sort.by("nome"));
    }

    public Optional<Aluno> buscarAluno(long id) {
        return alunoRepository.findById(id);
    }

    @Transactional
    public Materia cadastrarMateria(Materia materia) {
        if (!professorRepository.existsById(materia.getProfessorId())) {
            throw new EscolaException("Professor não encontrado: " + materia.getProfessorId());
        }
        return materiaRepository.save(materia);
    }

    public List<Materia> listarMaterias() {
        return materiaRepository.findAll(Sort.by("nome"));
    }

    @Transactional
    public Nota registrarNota(Nota nota) {
        if (!alunoRepository.existsById(nota.getAlunoId())) {
            throw new EscolaException("Aluno não encontrado: " + nota.getAlunoId());
        }
        if (!materiaRepository.existsById(nota.getMateriaId())) {
            throw new EscolaException("Matéria não encontrada: " + nota.getMateriaId());
        }
        return notaRepository.save(nota);
    }

    public List<Nota> listarNotas() {
        return notaRepository.findAll(Sort.by("id"));
    }

    public List<Nota> listarNotasDoAluno(long alunoId) {
        if (!alunoRepository.existsById(alunoId)) {
            throw new EscolaException("Aluno não encontrado: " + alunoId);
        }
        return notaRepository.findByAlunoIdOrderById(alunoId);
    }

    public double calcularMediaDoAluno(long alunoId) {
        List<Nota> notas = listarNotasDoAluno(alunoId);
        if (notas.isEmpty()) {
            throw new EscolaException("Aluno não possui notas registradas");
        }
        return notas.stream()
                .mapToDouble(Nota::getValor)
                .average()
                .orElseThrow();
    }

    private Aluno enriquecerEndereco(Aluno aluno) {
        Optional<ViaCepClient.Endereco> endereco = viaCepClient.buscarPorCep(aluno.getCep());
        if (endereco.isEmpty()) {
            return aluno;
        }
        ViaCepClient.Endereco dados = endereco.get();
        return aluno.comEndereco(dados.cep(), dados.logradouro(), dados.localidade(), dados.uf());
    }
}
