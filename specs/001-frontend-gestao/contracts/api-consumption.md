# API Consumption Contract: Frontend → Backend

**Feature**: `001-frontend-gestao` | **Date**: 2026-07-13

Base URL: mesma origem (`''`) quando UI servida pelo Spring Boot na porta 8080.

OpenAPI completa: `http://localhost:8080/swagger-ui.html`

## Endpoints utilizados

### Health

```http
GET /health
→ 200 { "status": "ok" }
```

Uso: verificação opcional no carregamento do dashboard.

### Professores

```http
GET /professores
→ 200 [ { "id", "nome", "email", "especialidade" }, ... ]

GET /professores/{id}
→ 200 Professor | 404

POST /professores
Content-Type: application/json
{ "nome", "email", "especialidade" }
→ 201 Professor | 400 { "erro" }
```

### Matérias

```http
GET /materias
→ 200 [ { "id", "nome", "cargaHoraria", "professorId" }, ... ]

POST /materias
{ "nome", "cargaHoraria", "professorId" }
→ 201 Materia | 400 { "erro" }
```

### Alunos

```http
GET /alunos
→ 200 [ { "id", "nome", "email", "matricula", "cep", "logradouro", "cidade", "uf" }, ... ]

GET /alunos/{id}
→ 200 Aluno | 404

POST /alunos
{ "nome", "email", "matricula", "cep"? }
→ 201 Aluno (com endereço enriquecido se CEP válido) | 400 { "erro" }

GET /alunos/{id}/notas
→ 200 [ { "id", "alunoId", "materiaId", "valor" }, ... ] | 400 { "erro" }

GET /alunos/{id}/media
→ 200 { "alunoId", "media" } | 400 { "erro" }  // sem notas ou aluno inexistente
```

**Frontend**: chamar `/notas` primeiro; só chamar `/media` se houver notas.

### Notas

```http
GET /notas
→ 200 [ { "id", "alunoId", "materiaId", "valor" }, ... ]

POST /notas
{ "alunoId", "materiaId", "valor" }
→ 201 Nota | 400 { "erro" }
```

## Cliente `api.js` (interface)

```javascript
// Funções expostas (contrato interno front/)
api.getProfessores()
api.getProfessor(id)
api.createProfessor(body)
api.getMaterias()
api.createMateria(body)
api.getAlunos()
api.getAluno(id)
api.createAluno(body)
api.getNotasAluno(alunoId)
api.getMediaAluno(alunoId)   // retorna null se sem notas (trata 400)
api.getNotas()
api.createNota(body)
api.getHealth()
```

Todas retornam `Promise` e lançam/rejeitam com mensagem amigável derivada de `ApiErrorResponse.erro`.

## Ordem de carregamento (joins)

1. **materias.html**: `GET /professores` → mapa `id → nome`; depois `GET /materias`.
2. **notas.html**: `GET /alunos` + `GET /materias` → mapas; depois `GET /notas`.
3. **aluno-detalhe.html**: `GET /alunos/{id}`; `GET /alunos/{id}/notas`; `GET /materias` para nomes; `/media` condicional.
4. **index.html (gráfico)**: `GET /alunos`; para cada aluno tentar média; agregar faixas.

## Códigos HTTP — tratamento UI

| Código | Tratamento |
|--------|------------|
| 200/201 | Sucesso |
| 400 | Exibir `erro` traduzido se necessário |
| 404 | "Registro não encontrado" |
| 0 / network | Mensagem de conexão |
| 500 | "Erro interno. Tente novamente." |

## Alteração mínima de backend (implementação)

Adicionar `WebMvcConfig` em `dojo.escola.api.config` registrando:

```java
registry.addResourceHandler("/**")
    .addResourceLocations("classpath:/static/", "file:front/");
```

Prioridade: controllers REST prevalecem sobre arquivos estáticos com mesmo path pattern.
