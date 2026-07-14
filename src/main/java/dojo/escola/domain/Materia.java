package dojo.escola.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "materias")
@Schema(description = "Matéria ofertada pela escola")
public class Materia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "carga_horaria", nullable = false)
    private int cargaHoraria;

    @Column(name = "professor_id", nullable = false)
    private Long professorId;

    protected Materia() {
    }

    public Materia(String nome, int cargaHoraria, Long professorId) {
        this(null, nome, cargaHoraria, professorId);
    }

    public Materia(Long id, String nome, int cargaHoraria, Long professorId) {
        validar(nome, cargaHoraria, professorId);
        this.id = id;
        this.nome = nome;
        this.cargaHoraria = cargaHoraria;
        this.professorId = professorId;
    }

    private static void validar(String nome, int cargaHoraria, Long professorId) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da matéria é obrigatório");
        }
        if (cargaHoraria <= 0) {
            throw new IllegalArgumentException("Carga horária deve ser positiva");
        }
        if (professorId == null) {
            throw new IllegalArgumentException("Professor da matéria é obrigatório");
        }
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    public Long getProfessorId() {
        return professorId;
    }
}
