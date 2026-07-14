# Escola

Sistema de cadastro escolar com professores, alunos, matérias e notas.

## Funcionalidades

- Cadastro de **professores**, **alunos**, **matérias** e **notas**
- Cálculo de **média** por aluno
- Persistência em banco **H2** ou **SQLite**
- **API REST** para todas as operações
- Consulta de endereço via **API externa** (ViaCEP) no cadastro de alunos

## Requisitos

- Java 17+
- Maven 3.6+

## Build e Testes

```bash
cd escola
mvn clean test
```

### Cobertura de testes (JaCoCo)

Após executar os testes, o relatório HTML fica em:

```
target/site/jacoco/index.html
```

Para gerar apenas o relatório:

```bash
mvn test jacoco:report
```

## Executar a API

Com H2 (padrão):

```bash
mvn spring-boot:run
```

Alternativa (exec plugin):

```bash
mvn exec:java
```

Com SQLite:

```bash
set DB_TYPE=SQLITE
set DB_PATH=./data/escola.db
mvn spring-boot:run
```

## Frontend de gestão

O painel web fica em `front/` (SB Admin 2) e é servido pela mesma aplicação Spring Boot na porta 8080.

1. Suba a API: `mvn spring-boot:run`
2. Abra no navegador: **http://localhost:8080/index.html**

Páginas principais:

| Página | URL |
|--------|-----|
| Dashboard | `/index.html` |
| Professores | `/professores.html` |
| Alunos | `/alunos.html` |
| Detalhe do aluno | `/aluno-detalhe.html?id={id}` |
| Matérias | `/materias.html` |
| Notas | `/notas.html` |

Validação manual end-to-end: `specs/001-frontend-gestao/quickstart.md`

Variáveis de ambiente:

| Variável  | Padrão        | Descrição                          |
|-----------|---------------|------------------------------------|
| `DB_TYPE` | `H2`          | `H2` ou `SQLITE`                   |
| `DB_PATH` | `./data/escola` | Caminho do arquivo do banco      |
| `PORT`    | `8080`        | Porta da API REST                  |

## Endpoints da API

| Método | Rota                    | Descrição                    |
|--------|-------------------------|------------------------------|
| GET    | `/health`               | Status da aplicação          |
| GET    | `/professores`          | Lista professores            |
| POST   | `/professores`          | Cadastra professor           |
| GET    | `/professores/{id}`     | Busca professor              |
| GET    | `/alunos`               | Lista alunos                 |
| POST   | `/alunos`               | Cadastra aluno               |
| GET    | `/alunos/{id}`          | Busca aluno                  |
| GET    | `/alunos/{id}/notas`    | Notas do aluno               |
| GET    | `/alunos/{id}/media`    | Média do aluno               |
| GET    | `/materias`             | Lista matérias               |
| POST   | `/materias`             | Cadastra matéria             |
| GET    | `/notas`                | Lista notas                  |
| POST   | `/notas`                | Registra nota                |

### Exemplo

```bash
curl -X POST http://localhost:8080/professores ^
  -H "Content-Type: application/json" ^
  -d "{\"nome\":\"Ana\",\"email\":\"ana@escola.com\",\"especialidade\":\"Matemática\"}"
```

## Estrutura do Projeto

```
escola/
├── pom.xml
├── README.md
├── front/               # Frontend SB Admin 2 (HTML/CSS/JS)
└── src/
    ├── main/java/dojo/escola/
    │   ├── EscolaApplication.java
    │   ├── api/           # REST API (Javalin)
    │   ├── db/            # JDBC (H2 / SQLite)
    │   ├── domain/        # Entidades
    │   ├── external/      # Cliente HTTP (ViaCEP)
    │   └── service/       # Regras de negócio
    └── test/java/dojo/escola/
        ├── api/
        ├── db/
        ├── domain/
        ├── external/
        └── service/
```

## Stack

- **JUnit 5** — automação de testes
- **JaCoCo** — análise de cobertura
- **H2 / SQLite** — banco de dados embarcado
- **Javalin** — API REST
- **Gson** — serialização JSON
- **HttpClient (JDK)** — consumo de API externa
