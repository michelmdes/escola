package dojo.escola.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notas")
@Schema(description = "Nota de um aluno em uma matéria")
public class Nota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aluno_id", nullable = false)
    private Long alunoId;

    @Column(name = "materia_id", nullable = false)
    private Long materiaId;

    @Column(nullable = false)
    private double valor;

    protected Nota() {
    }

    public Nota(Long alunoId, Long materiaId, double valor) {
        this(null, alunoId, materiaId, valor);
    }

    public Nota(Long id, Long alunoId, Long materiaId, double valor) {
        validar(alunoId, materiaId, valor);
        this.id = id;
        this.alunoId = alunoId;
        this.materiaId = materiaId;
        this.valor = valor;
    }

    private static void validar(Long alunoId, Long materiaId, double valor) {
        if (alunoId == null) {
            throw new IllegalArgumentException("Aluno da nota é obrigatório");
        }
        if (materiaId == null) {
            throw new IllegalArgumentException("Matéria da nota é obrigatória");
        }
        if (valor < 0 || valor > 10) {
            throw new IllegalArgumentException("Nota deve estar entre 0 e 10");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getAlunoId() {
        return alunoId;
    }

    public Long getMateriaId() {
        return materiaId;
    }

    public double getValor() {
        return valor;
    }
}
