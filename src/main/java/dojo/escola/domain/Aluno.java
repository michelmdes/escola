package dojo.escola.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "alunos")
@Schema(description = "Aluno matriculado")
public class Aluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, unique = true, length = 20)
    private String matricula;

    @Column(length = 10)
    private String cep;

    @Column(length = 200)
    private String logradouro;

    @Column(length = 100)
    private String cidade;

    @Column(length = 2)
    private String uf;

    protected Aluno() {
    }

    public Aluno(String nome, String email, String matricula) {
        this(null, nome, email, matricula, null, null, null, null);
    }

    public Aluno(String nome, String email, String matricula, String cep, String logradouro, String cidade, String uf) {
        this(null, nome, email, matricula, cep, logradouro, cidade, uf);
    }

    public Aluno(Long id, String nome, String email, String matricula, String cep, String logradouro, String cidade, String uf) {
        validar(nome, email, matricula);
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.matricula = matricula;
        this.cep = cep;
        this.logradouro = logradouro;
        this.cidade = cidade;
        this.uf = uf;
    }

    private static void validar(String nome, String email, String matricula) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do aluno é obrigatório");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email do aluno é obrigatório");
        }
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("Matrícula do aluno é obrigatória");
        }
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getCep() {
        return cep;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getUf() {
        return uf;
    }

    public Aluno comEndereco(String cep, String logradouro, String cidade, String uf) {
        return new Aluno(id, nome, email, matricula, cep, logradouro, cidade, uf);
    }
}
