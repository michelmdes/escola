# UI Page Contract: Frontend de Gestão Escolar

**Feature**: `001-frontend-gestao` | **Date**: 2026-07-13

Contrato entre páginas HTML em `front/` e a API REST. Referência visual: `front/startbootstrap-sb-admin-2-gh-pages/`.

## Páginas

| Arquivo | User Story | Referência SB Admin 2 | Descrição |
|---------|------------|----------------------|-----------|
| `front/index.html` | US1 | `index.html`, `charts.html` | Dashboard: 4 cards + gráfico faixas de média + sidebar |
| `front/professores.html` | US2 | `tables.html`, modals | Tabela DataTables + modal "Novo Professor" |
| `front/materias.html` | US3 | `tables.html`, modals | Tabela + modal com select de professor |
| `front/alunos.html` | US4 | `tables.html`, modals | Tabela + modal cadastro + botão "Ver" |
| `front/aluno-detalhe.html` | US4 | `blank.html` | Dados do aluno + tabela notas + média |
| `front/notas.html` | US5 | `tables.html`, modals | Tabela + modal com selects aluno/matrícula |

## Layout compartilhado (todas exceto futuras telas de login)

- `#wrapper` → `#accordionSidebar` (menu Escola PT-BR) + `#content-wrapper`
- Itens menu: Dashboard, Professores, Alunos, Matérias, Notas
- Topbar mínima (toggle sidebar); sem login nesta versão
- Scripts comuns: jQuery, Bootstrap, `sb-admin-2.min.js`, `js/api.js`, `js/layout.js`

## Modais de cadastro (FR-018)

| Página | Modal ID sugerido | Campos | POST |
|--------|-------------------|--------|------|
| professores.html | `#modalProfessor` | nome, email, especialidade | `/professores` |
| materias.html | `#modalMateria` | nome, cargaHoraria, professorId | `/materias` |
| alunos.html | `#modalAluno` | nome, email, matricula, cep | `/alunos` |
| notas.html | `#modalNota` | alunoId, materiaId, valor | `/notas` |

Comportamento: validação HTML5 + JS antes do POST; sucesso → toast/alert, fechar modal, recarregar DataTable; erro → exibir `erro` da API.

## Navegação

| Ação | Destino |
|------|---------|
| Menu "Dashboard" | `index.html` |
| Menu "Professores" | `professores.html` |
| Botão "Ver" na linha do aluno | `aluno-detalhe.html?id={id}` |
| Link voltar (detalhe) | `alunos.html` |

## Mensagens obrigatórias (PT-BR)

| Situação | Mensagem |
|----------|----------|
| Lista vazia | "Nenhum registro encontrado." + botão Novo |
| CEP não encontrado | "CEP não encontrado. Aluno cadastrado sem endereço completo." |
| Aluno sem notas | "Sem notas registradas" / média "Indisponível" |
| Gráfico sem dados | "Sem dados de desempenho ainda" |
| API indisponível | "Não foi possível conectar ao servidor. Tente novamente." |
| Sem professores (matérias) | "Cadastre um professor antes de criar matérias." |

## Assets compartilhados

```text
front/
├── css/sb-admin-2.min.css      # copiado do exemplo
├── css/escola.css              # ajustes mínimos Escola
├── js/api.js                   # cliente REST
├── js/layout.js                # menu ativo, utilitários UI
├── js/dashboard.js
├── js/professores.js
├── js/materias.js
├── js/alunos.js
├── js/aluno-detalhe.js
├── js/notas.js
└── vendor/                     # jquery, bootstrap, datatables, chart.js, fontawesome
```
