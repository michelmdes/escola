# Dicionário de Dados — Escola

Documentação das entidades de domínio do projeto **escola**, com base nos modelos em `src/main/java/dojo/escola/domain/` e nas regras de validação cobertas por `src/test/java/dojo/escola/domain/DomainValidationTest.java`.

Scripts DDL correspondentes: `sql/h2/` e `sql/sqlite/`.

---

## Visão geral

| Entidade Java | Tabela        | Descrição                                      |
|---------------|---------------|------------------------------------------------|
| `Professor`   | `professores` | Docente responsável por matérias               |
| `Aluno`       | `alunos`      | Estudante matriculado na escola                |
| `Materia`     | `materias`    | Disciplina ministrada por um professor           |
| `Nota`        | `notas`       | Avaliação de um aluno em uma matéria           |

---

## Diagrama de relacionamentos

```mermaid
erDiagram
    professores ||--o{ materias : ministra
    alunos ||--o{ notas : recebe
    materias ||--o{ notas : avalia

    professores {
        bigint id PK
        varchar nome
        varchar email UK
        varchar especialidade
    }

    alunos {
        bigint id PK
        varchar nome
        varchar email UK
        varchar matricula UK
        varchar cep
        varchar logradouro
        varchar cidade
        varchar uf
    }

    materias {
        bigint id PK
        varchar nome
        int carga_horaria
        bigint professor_id FK
    }

    notas {
        bigint id PK
        bigint aluno_id FK
        bigint materia_id FK
        decimal valor
    }
```

---

## Convenções

| Aspecto              | Domínio (Java)     | Banco (H2)                          | Banco (SQLite)              |
|----------------------|--------------------|-------------------------------------|-----------------------------|
| Identificador        | `Long id`          | `BIGINT IDENTITY`                   | `INTEGER AUTOINCREMENT`     |
| Texto curto          | `String`           | `VARCHAR(n)`                        | `TEXT`                      |
| Texto opcional       | `String` nullable  | coluna nullable                     | coluna nullable             |
| Inteiro              | `int`              | `INT`                               | `INTEGER`                   |
| Decimal              | `double`           | `DECIMAL(4,2)`                      | `REAL`                      |
| Nomenclatura colunas | camelCase no Java  | snake_case no banco                 | snake_case no banco         |

---

## Professor

**Classe:** `dojo.escola.domain.Professor`  
**Tabela:** `professores`  
**Descrição:** Representa um professor cadastrado na escola.

### Atributos

| Atributo Java   | Coluna DB       | Tipo Java | Tipo DB (H2)     | Obrigatório | Restrições                          | Descrição                          |
|-----------------|-----------------|-----------|------------------|-------------|-------------------------------------|------------------------------------|
| `id`            | `id`            | `Long`    | `BIGINT`         | Sim (PK)    | Gerado automaticamente              | Identificador único do professor   |
| `nome`          | `nome`          | `String`  | `VARCHAR(100)`   | Sim         | Não vazio                           | Nome completo do professor         |
| `email`         | `email`         | `String`  | `VARCHAR(100)`   | Sim         | Não vazio; único na tabela          | Endereço de e-mail                 |
| `especialidade` | `especialidade` | `String`  | `VARCHAR(100)`   | Não         | —                                   | Área de especialização do docente  |

### Regras de validação (domínio)

| Regra | Condição                         | Mensagem de erro                      | Teste |
|-------|----------------------------------|---------------------------------------|-------|
| R01   | `nome` nulo ou em branco         | "Nome do professor é obrigatório"     | `rejeitaProfessorSemNome` |
| R02   | `email` nulo ou em branco        | "Email do professor é obrigatório"    | —     |

### Relacionamentos

| Tipo        | Entidade relacionada | Cardinalidade | Observação                          |
|-------------|----------------------|---------------|-------------------------------------|
| Composição  | `Materia`            | 1:N           | Um professor pode ministrar N matérias |

---

## Aluno

**Classe:** `dojo.escola.domain.Aluno`  
**Tabela:** `alunos`  
**Descrição:** Representa um aluno matriculado. Campos de endereço podem ser preenchidos manualmente ou enriquecidos via API externa (ViaCEP) no cadastro.

### Atributos

| Atributo Java | Coluna DB    | Tipo Java | Tipo DB (H2)     | Obrigatório | Restrições                 | Descrição                              |
|---------------|--------------|-----------|------------------|-------------|----------------------------|----------------------------------------|
| `id`          | `id`         | `Long`    | `BIGINT`         | Sim (PK)    | Gerado automaticamente     | Identificador único do aluno           |
| `nome`        | `nome`       | `String`  | `VARCHAR(100)`   | Sim         | Não vazio                  | Nome completo do aluno                 |
| `email`       | `email`      | `String`  | `VARCHAR(100)`   | Sim         | Não vazio; único na tabela | Endereço de e-mail                     |
| `matricula`   | `matricula`  | `String`  | `VARCHAR(20)`    | Sim         | Não vazio; único na tabela | Código de matrícula do aluno           |
| `cep`         | `cep`        | `String`  | `VARCHAR(10)`    | Não         | —                          | CEP informado no cadastro              |
| `logradouro`  | `logradouro` | `String`  | `VARCHAR(200)`   | Não         | —                          | Rua ou avenida do endereço             |
| `cidade`      | `cidade`     | `String`  | `VARCHAR(100)`   | Não         | —                          | Município do endereço                  |
| `uf`          | `uf`         | `String`  | `VARCHAR(2)`     | Não         | —                          | Unidade federativa (sigla de 2 letras) |

### Regras de validação (domínio)

| Regra | Condição                         | Mensagem de erro                      |
|-------|----------------------------------|---------------------------------------|
| R01   | `nome` nulo ou em branco         | "Nome do aluno é obrigatório"         |
| R02   | `email` nulo ou em branco        | "Email do aluno é obrigatório"        |
| R03   | `matricula` nula ou em branco    | "Matrícula do aluno é obrigatória"    |

### Relacionamentos

| Tipo        | Entidade relacionada | Cardinalidade | Observação                          |
|-------------|----------------------|---------------|-------------------------------------|
| Composição  | `Nota`               | 1:N           | Um aluno pode possuir N notas       |

---

## Matéria

**Classe:** `dojo.escola.domain.Materia`  
**Tabela:** `materias`  
**Descrição:** Disciplina ofertada pela escola, vinculada a um professor responsável.

### Atributos

| Atributo Java  | Coluna DB      | Tipo Java | Tipo DB (H2)     | Obrigatório | Restrições                          | Descrição                          |
|----------------|----------------|-----------|------------------|-------------|-------------------------------------|------------------------------------|
| `id`           | `id`           | `Long`    | `BIGINT`         | Sim (PK)    | Gerado automaticamente              | Identificador único da matéria     |
| `nome`         | `nome`         | `String`  | `VARCHAR(100)`   | Sim         | Não vazio                           | Nome da disciplina                 |
| `cargaHoraria` | `carga_horaria`| `int`     | `INT`            | Sim         | Valor inteiro > 0                   | Carga horária em horas             |
| `professorId`  | `professor_id` | `Long`    | `BIGINT`         | Sim (FK)    | Referencia `professores.id`         | Professor responsável pela matéria |

### Regras de validação (domínio)

| Regra | Condição                         | Mensagem de erro                      | Teste |
|-------|----------------------------------|---------------------------------------|-------|
| R01   | `nome` nulo ou em branco         | "Nome da matéria é obrigatório"       | —     |
| R02   | `cargaHoraria` ≤ 0               | "Carga horária deve ser positiva"     | `rejeitaMateriaSemCargaHoraria` |
| R03   | `professorId` nulo               | "Professor da matéria é obrigatório"  | —     |

### Relacionamentos

| Tipo        | Entidade relacionada | Cardinalidade | Observação                              |
|-------------|----------------------|---------------|-----------------------------------------|
| Associação  | `Professor`          | N:1           | Cada matéria pertence a um professor    |
| Composição  | `Nota`               | 1:N           | Uma matéria pode ter N notas registradas |

---

## Nota

**Classe:** `dojo.escola.domain.Nota`  
**Tabela:** `notas`  
**Descrição:** Registro de desempenho de um aluno em uma matéria específica.

### Atributos

| Atributo Java | Coluna DB   | Tipo Java | Tipo DB (H2)     | Obrigatório | Restrições                          | Descrição                          |
|---------------|-------------|-----------|------------------|-------------|-------------------------------------|------------------------------------|
| `id`          | `id`        | `Long`    | `BIGINT`         | Sim (PK)    | Gerado automaticamente              | Identificador único da nota        |
| `alunoId`     | `aluno_id`  | `Long`    | `BIGINT`         | Sim (FK)    | Referencia `alunos.id`              | Aluno avaliado                     |
| `materiaId`   | `materia_id`| `Long`    | `BIGINT`         | Sim (FK)    | Referencia `materias.id`            | Matéria avaliada                   |
| `valor`       | `valor`     | `double`  | `DECIMAL(4,2)`   | Sim         | 0 ≤ valor ≤ 10                      | Nota numérica do aluno             |

### Regras de validação (domínio)

| Regra | Condição                         | Mensagem de erro                      | Teste |
|-------|----------------------------------|---------------------------------------|-------|
| R01   | `alunoId` nulo                   | "Aluno da nota é obrigatório"         | —     |
| R02   | `materiaId` nulo                 | "Matéria da nota é obrigatória"       | —     |
| R03   | `valor` < 0 ou `valor` > 10      | "Nota deve estar entre 0 e 10"        | `rejeitaNotaForaDoIntervalo` |

### Regras de validação (banco)

| Regra | Condição              | Implementação                          |
|-------|-----------------------|----------------------------------------|
| R04   | `valor` fora de 0–10  | `CHECK (valor >= 0 AND valor <= 10)`   |

### Relacionamentos

| Tipo        | Entidade relacionada | Cardinalidade | Observação                          |
|-------------|----------------------|---------------|-------------------------------------|
| Associação  | `Aluno`              | N:1           | Cada nota pertence a um aluno       |
| Associação  | `Materia`            | N:1           | Cada nota pertence a uma matéria    |

---

## Índices e integridade referencial

| Tabela        | Constraint / Índice | Coluna(s)     | Tipo        |
|---------------|---------------------|---------------|-------------|
| `professores` | PK                  | `id`          | Primary Key |
| `professores` | UK                  | `email`       | Unique      |
| `alunos`      | PK                  | `id`          | Primary Key |
| `alunos`      | UK                  | `email`       | Unique      |
| `alunos`      | UK                  | `matricula`   | Unique      |
| `materias`    | PK                  | `id`          | Primary Key |
| `materias`    | FK                  | `professor_id`| → `professores(id)` |
| `notas`       | PK                  | `id`          | Primary Key |
| `notas`       | FK                  | `aluno_id`    | → `alunos(id)` |
| `notas`       | FK                  | `materia_id`  | → `materias(id)` |
| `notas`       | CHECK               | `valor`       | Entre 0 e 10 |

---

## Ordem de criação das tabelas

1. `professores`
2. `alunos`
3. `materias` (depende de `professores`)
4. `notas` (depende de `alunos` e `materias`)

No SQLite, executar `sql/sqlite/00-init.sql` (`PRAGMA foreign_keys = ON`) antes dos demais scripts.

---

## Referências

| Recurso              | Caminho                                              |
|----------------------|------------------------------------------------------|
| Modelos de domínio   | `src/main/java/dojo/escola/domain/`                  |
| Testes de validação  | `src/test/java/dojo/escola/domain/DomainValidationTest.java` |
| DDL H2               | `sql/h2/`                                            |
| DDL SQLite           | `sql/sqlite/`                                        |
