# Tasks: Frontend de Gestão Escolar

**Input**: Design documents from `/specs/001-frontend-gestao/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Não solicitados na spec — validação manual via quickstart.md.

**Organization**: Tasks grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1–US5)
- Include exact file paths in descriptions

## Path Conventions

- **Frontend Escola**: `front/` (HTML, css/, js/, vendor/)
- **Backend (infra)**: `src/main/java/dojo/escola/api/config/WebMvcConfig.java`
- **Referência (read-only)**: `front/startbootstrap-sb-admin-2-gh-pages/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Estrutura base e assets SB Admin 2 em `front/`

- [x] T001 Create directory structure `front/css/` and `front/js/` per plan.md
- [x] T002 [P] Copy SB Admin 2 assets from `front/startbootstrap-sb-admin-2-gh-pages/` to `front/` (`css/sb-admin-2.min.css`, `js/sb-admin-2.min.js`, entire `vendor/` tree)
- [x] T003 [P] Create initial `front/css/escola.css` with Escola branding placeholders (sidebar brand, card colors)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Infraestrutura compartilhada que DEVE estar pronta antes das user stories

**⚠️ CRITICAL**: Nenhuma user story pode começar até esta fase estar completa

- [x] T004 Create `src/main/java/dojo/escola/api/config/WebMvcConfig.java` to serve `file:front/` on same origin (per contracts/api-consumption.md)
- [x] T005 Implement `front/js/api.js` REST client (`getProfessores`, `createProfessor`, `getMaterias`, `createMateria`, `getAlunos`, `getAluno`, `createAluno`, `getNotasAluno`, `getMediaAluno`, `getNotas`, `createNota`, error handling for `ApiErrorResponse`)
- [x] T006 Implement `front/js/layout.js` with sidebar menu PT-BR (Dashboard, Professores, Alunos, Matérias, Notas), active-page helper, and shared alert/toast helpers for success/error messages

**Checkpoint**: Foundation ready — user story implementation can now begin

---

## Phase 3: User Story 1 - Dashboard e Navegação (Priority: P1) 🎯 MVP

**Goal**: Painel inicial com contadores, gráfico de médias e navegação lateral consistente

**Independent Test**: Abrir `http://localhost:8080/index.html`, ver 4 cards com totais, gráfico ou placeholder "Sem dados de desempenho ainda", navegar pelo menu sem erro

### Implementation for User Story 1

- [x] T007 [US1] Create `front/index.html` adapted from `front/startbootstrap-sb-admin-2-gh-pages/index.html` and `charts.html` — sidebar Escola, 4 stat cards, chart area with `<canvas id="chartMedias">`, load shared scripts
- [x] T008 [US1] Implement `front/js/dashboard.js` to fetch totals via api.js, build Chart.js bar chart of media distribution buckets (0–2, 2–4, 4–6, 6–8, 8–10), show placeholder when no student has grades

**Checkpoint**: Dashboard funcional e navegável de forma independente

---

## Phase 4: User Story 2 - Gerenciar Professores (Priority: P2)

**Goal**: Listar e cadastrar professores via modal

**Independent Test**: Em `professores.html`, listar professores, abrir modal Novo, cadastrar e ver registro na tabela

### Implementation for User Story 2

- [x] T009 [US2] Create `front/professores.html` from `tables.html` pattern — DataTable, "Novo" button, Bootstrap modal `#modalProfessor` (nome, email, especialidade fields)
- [x] T010 [US2] Implement `front/js/professores.js` — load table via `GET /professores`, DataTables init, modal submit to `POST /professores`, client validation, empty state with Novo button

**Checkpoint**: Professores listagem + cadastro independentes do restante

---

## Phase 5: User Story 3 - Gerenciar Matérias (Priority: P3)

**Goal**: Listar e cadastrar matérias vinculadas a professor

**Independent Test**: Cadastrar matéria com professor selecionado; tabela exibe nome do professor (join client-side)

### Implementation for User Story 3

- [x] T011 [US3] Create `front/materias.html` — DataTable, modal `#modalMateria` (nome, cargaHoraria, professorId select)
- [x] T012 [US3] Implement `front/js/materias.js` — prefetch professors for select and name join, block modal with message if no professors, validate cargaHoraria > 0, POST `/materias`

**Checkpoint**: Matérias funcional; depende de professores existentes para cadastro

---

## Phase 6: User Story 4 - Gerenciar Alunos (Priority: P4)

**Goal**: Listar/cadastrar alunos, página de detalhe com notas e média

**Independent Test**: Cadastrar aluno, botão Ver abre detalhe; aluno sem notas mostra "Sem notas registradas" e média "Indisponível"

### Implementation for User Story 4

- [x] T013 [US4] Create `front/alunos.html` — DataTable (nome, email, matricula, cidade), modal `#modalAluno`, "Ver" link per row to `aluno-detalhe.html?id={id}`
- [x] T014 [US4] Implement `front/js/alunos.js` — modal cadastro POST `/alunos`, show CEP warning when address fields empty after success, validation for required fields
- [x] T015 [US4] Create `front/aluno-detalhe.html` from `blank.html` — student info card, notas table, media display, link back to `alunos.html`
- [x] T016 [US4] Implement `front/js/aluno-detalhe.js` — parse `?id=` query param, `GET /alunos/{id}`, `GET /alunos/{id}/notas`, resolve materia names, call `/media` only if notas exist else show "Indisponível"

**Checkpoint**: Fluxo completo de alunos incluindo detalhe

---

## Phase 7: User Story 5 - Gerenciar Notas (Priority: P5)

**Goal**: Listar e registrar notas com selects de aluno e matéria

**Independent Test**: Registrar nota 0–10, aparece na listagem com nomes resolvidos; valor 11 rejeitado

### Implementation for User Story 5

- [x] T017 [US5] Create `front/notas.html` — DataTable, modal `#modalNota` (alunoId, materiaId selects, valor)
- [x] T018 [US5] Implement `front/js/notas.js` — prefetch alunos/materias for selects and table join, validate 0 ≤ valor ≤ 10, POST `/notas`, empty state when no alunos or materias

**Checkpoint**: Ciclo operacional completo (professores → matérias → alunos → notas)

---

## Phase 8: Polish & Cross-Cutting Concerns

**Purpose**: Consistência visual, documentação e validação final

- [x] T019 [P] Finalize `front/css/escola.css` — empty states, modal sizing, chart container, responsive tweaks for tablet
- [x] T020 Update `README.md` with frontend section (URL `http://localhost:8080/index.html`, `mvn spring-boot:run`, pointer to `front/`)
- [x] T021 Execute manual validation scenarios from `specs/001-frontend-gestao/quickstart.md` and fix any gaps found

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately
- **Foundational (Phase 2)**: Depends on Setup — **BLOCKS all user stories**
- **US1 (Phase 3)**: Depends on Foundational only
- **US2 (Phase 4)**: Depends on Foundational only
- **US3 (Phase 5)**: Depends on Foundational; cadastro requires professors data (runtime dependency, not task dependency)
- **US4 (Phase 6)**: Depends on Foundational; detalhe notas enriched if US5 data exists (runtime)
- **US5 (Phase 7)**: Depends on Foundational; runtime needs alunos + matérias for meaningful test
- **Polish (Phase 8)**: Depends on all desired user stories

### User Story Dependencies

- **US1 (P1)**: Independent after Foundational — **MVP**
- **US2 (P2)**: Independent after Foundational
- **US3 (P3)**: Independent after Foundational (UI); needs professors in DB to test cadastro
- **US4 (P4)**: Independent after Foundational; detalhe notas testable after US5 or manual API seed
- **US5 (P5)**: Independent after Foundational; needs alunos + matérias in DB to test cadastro

### Within Each User Story

- HTML page before page-specific JS
- Shared api.js/layout.js must exist (Foundational) before any story JS

### Parallel Opportunities

- **Phase 1**: T002 and T003 in parallel after T001
- **After Foundational**: US1 and US2 can proceed in parallel (different HTML/JS files)
- **US4**: T013/T014 (alunos.html/js) parallel with T015/T016 (detalhe) only after alunos list pattern exists — sequential recommended: T013→T014→T015→T016
- **Phase 8**: T019 parallel with T020; T021 last

---

## Parallel Example: After Foundational

```bash
# Developer A — US1 Dashboard:
T007 front/index.html
T008 front/js/dashboard.js

# Developer B — US2 Professores (parallel):
T009 front/professores.html
T010 front/js/professores.js
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational (CRITICAL)
3. Complete Phase 3: User Story 1 (Dashboard)
4. **STOP and VALIDATE**: index.html loads, cards show counts, menu navigates (other pages may 404 until built)
5. Demo if ready

### Incremental Delivery

1. Setup + Foundational → infra ready
2. US1 Dashboard → validate → demo
3. US2 Professores → validate → demo
4. US3 Matérias → validate → demo
5. US4 Alunos + detalhe → validate → demo
6. US5 Notas → validate → full system demo
7. Polish → README + quickstart pass

### Suggested MVP Scope

**User Story 1 (Dashboard + navegação)** — 2 story tasks (T007–T008) after Setup + Foundational (6 tasks). Total MVP path: **T001–T008**.

---

## Notes

- Do NOT modify `front/startbootstrap-sb-admin-2-gh-pages/` — copy/adapt only
- All UI text in Portuguese (PT-BR)
- Business rules stay in backend; frontend displays API responses only
- `mvn clean test` must remain green after T004 (no breaking backend changes)
