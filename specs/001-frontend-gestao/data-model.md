# Data Model: Frontend de Gestão Escolar

**Feature**: `001-frontend-gestao` | **Date**: 2026-07-13

Modelo de dados **consumido pela UI** (espelha entidades REST existentes). Validação de negócio permanece no backend.

## Professor

| Campo | Tipo | Obrigatório | Regras UI |
|-------|------|-------------|-----------|
| id | number | auto | Somente leitura; chave em joins |
| nome | string | sim | Não vazio |
| email | string | sim | Não vazio; exibir erro se duplicado (API) |
| especialidade | string | não | Texto livre |

**Relacionamentos**: 1:N com Matéria (`professorId`).

## Matéria

| Campo | Tipo | Obrigatório | Regras UI |
|-------|------|-------------|-----------|
| id | number | auto | Somente leitura |
| nome | string | sim | Não vazio |
| cargaHoraria | number | sim | Inteiro > 0 |
| professorId | number | sim | Select populado com professores; bloquear modal se lista vazia |

**Exibição na tabela**: `nome`, `cargaHoraria`, nome do professor (join local por `professorId`).

## Aluno

| Campo | Tipo | Obrigatório | Regras UI |
|-------|------|-------------|-----------|
| id | number | auto | Somente leitura; usado em `aluno-detalhe.html?id=` |
| nome | string | sim | Não vazio |
| email | string | sim | Não vazio; único (API) |
| matricula | string | sim | Não vazio; único (API) |
| cep | string | não | Opcional; enviado no POST |
| logradouro | string | não | Preenchido pelo backend após POST |
| cidade | string | não | Exibir na listagem quando presente |
| uf | string | não | Exibir no detalhe/modal pós-cadastro |

**Fluxo CEP**: Após POST bem-sucedido, exibir endereço retornado; se vazio e CEP informado, aviso de CEP não encontrado.

## Nota

| Campo | Tipo | Obrigatório | Regras UI |
|-------|------|-------------|-----------|
| id | number | auto | Somente leitura |
| alunoId | number | sim | Select de alunos |
| materiaId | number | sim | Select de matérias |
| valor | number | sim | 0 ≤ valor ≤ 10 |

**Exibição na tabela**: nome/matrícula do aluno + nome da matéria (join local).

## MediaResponse (detalhe aluno / dashboard)

| Campo | Tipo | Descrição |
|-------|------|-----------|
| alunoId | number | ID do aluno |
| media | number | Média aritmética 0–10 |

**UI**: Se aluno sem notas → não exibir número; mostrar "Indisponível".

## Dashboard (view model — calculado no cliente)

| Campo | Fonte | Descrição |
|-------|-------|-----------|
| totalProfessores | `GET /professores`.length | Card contador |
| totalAlunos | `GET /alunos`.length | Card contador |
| totalMaterias | `GET /materias`.length | Card contador |
| totalNotas | `GET /notas`.length | Card contador |
| faixasMedias | agregação de `/alunos/{id}/media` | Barras Chart.js: quantidade de alunos por faixa de média |

## ApiErrorResponse

| Campo | Tipo | Uso na UI |
|-------|------|-----------|
| erro | string | Toast/alert em português; nunca stack trace |

## State transitions (UI)

```text
[Listagem] --"Novo"--> [Modal aberto] --submit OK--> [Modal fechado] --> [Tabela atualizada]
[Listagem alunos] --"Ver"--> [aluno-detalhe.html?id=N]
[Dashboard] --sem médias--> [Placeholder gráfico]
```

Não há edição/exclusão nesta versão (fora do escopo).
