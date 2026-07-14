# Implementation Plan: Frontend de Gestão Escolar

**Branch**: `001-frontend-gestao` | **Date**: 2026-07-13 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-frontend-gestao/spec.md`

## Summary

Implementar interface web completa em `front/` usando SB Admin 2 (Bootstrap 4, jQuery, DataTables, Chart.js), consumindo a API REST Spring Boot existente. Entregas: dashboard com contadores e gráfico de médias, páginas de listagem com modais de cadastro para professores, matérias, alunos e notas, e página de detalhe do aluno. Backend recebe apenas configuração para servir arquivos estáticos de `front/` na mesma origem.

## Technical Context

**Language/Version**: Java 17 (backend); HTML5 / CSS3 / JavaScript ES6+ (frontend)

**Primary Dependencies**: Spring Boot 3.3 Web; Bootstrap 4 + SB Admin 2; jQuery; DataTables; Chart.js; Font Awesome (via `vendor/` do exemplo)

**Storage**: N/A no frontend (persistência via API → H2/JPA no backend)

**Testing**: JUnit 5 + MockMvc (backend, regressão); validação manual UI via [quickstart.md](./quickstart.md)

**Target Platform**: Navegador desktop/tablet; servidor Spring Boot (Windows/Linux)

**Project Type**: Web application (API Java + UI estática em `front/`)

**Performance Goals**: Carregamento inicial < 3s em localhost; listagens escolares (< 500 registros) fluidas com DataTables client-side

**Constraints**: Sem SPA; sem alterar `front/startbootstrap-sb-admin-2-gh-pages/`; textos PT-BR; mesma origem API/UI

**Scale/Scope**: 6 páginas HTML, ~8 scripts JS, 1 config Spring; 5 user stories

## Verificação da Constituição

*GATE: Deve passar antes da Fase 0 (pesquisa). Reavaliar após o design da Fase 1.*

Referência: `.specify/memory/constitution.md`

- [x] **I. Arquitetura em Camadas**: Frontend em `front/`; única mudança backend é `WebMvcConfig` em `api/config/` (infra web, sem lógica de negócio)
- [x] **II. Contrato da API REST**: UI consome endpoints existentes; sem alteração de contratos REST
- [x] **III. Cobertura de Testes**: Backend mantém suite existente; UI validada manualmente (quickstart) — conforme fluxo v1.1.0 para telas
- [x] **IV. Integridade de Domínio**: Validação de nota/média/CEP permanece no servidor; JS só exibe e envia payloads
- [x] **V. Simplicidade**: HTML+SB Admin 2; sem React/Vue; Chart.js/DataTables já no tema de referência
- [x] **VI. Padrão de Frontend**: SB Admin 2, modais, DataTables, página detalhe; referência intocada
- [x] **Conformidade da stack**: Java 17, Spring Boot 3, Maven, Bootstrap 4 em `front/`

## Project Structure

### Documentation (this feature)

```text
specs/001-frontend-gestao/
├── plan.md              # This file
├── research.md          # Phase 0
├── data-model.md        # Phase 1
├── quickstart.md        # Phase 1
├── contracts/
│   ├── ui-pages.md
│   └── api-consumption.md
└── tasks.md             # Phase 2 (/speckit-tasks)
```

### Source Code (repository root)

```text
escola/
├── pom.xml
├── front/                              # UI Escola (implementação)
│   ├── index.html
│   ├── professores.html
│   ├── materias.html
│   ├── alunos.html
│   ├── aluno-detalhe.html
│   ├── notas.html
│   ├── css/
│   │   ├── sb-admin-2.min.css
│   │   └── escola.css
│   ├── js/
│   │   ├── api.js
│   │   ├── layout.js
│   │   ├── dashboard.js
│   │   ├── professores.js
│   │   ├── materias.js
│   │   ├── alunos.js
│   │   ├── aluno-detalhe.js
│   │   └── notas.js
│   └── vendor/                         # copiado do exemplo SB Admin 2
├── front/startbootstrap-sb-admin-2-gh-pages/   # referência (read-only)
└── src/main/java/dojo/escola/
    ├── api/config/WebMvcConfig.java    # NOVO — servir front/
    └── ...                             # demais camadas inalteradas
```

**Structure Decision**: Monorepo com backend Maven na raiz e frontend estático em `front/`, conforme constituição v1.1.0. Spring Boot expõe `front/` como recursos estáticos; API REST permanece nos controllers atuais.

## Complexity Tracking

> Nenhuma violação da constituição que exija justificativa.

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| — | — | — |

## Phase 0 Output

Ver [research.md](./research.md) — decisões sobre static serving, api.js, DataTables, Chart.js, joins client-side e modais.

## Phase 1 Output

| Artefato | Path |
|----------|------|
| Data model | [data-model.md](./data-model.md) |
| UI contract | [contracts/ui-pages.md](./contracts/ui-pages.md) |
| API consumption | [contracts/api-consumption.md](./contracts/api-consumption.md) |
| Validation guide | [quickstart.md](./quickstart.md) |

## Implementation Notes (for /speckit-tasks)

1. **Setup**: copiar assets `css/`, `js/sb-admin-2*.js`, `vendor/` do exemplo para `front/`.
2. **Backend**: criar `WebMvcConfig` + documentar URL no README.
3. **Shared**: `api.js`, `layout.js`, sidebar PT-BR em todas as páginas.
4. **Por US**: dashboard → professores → matérias → alunos (+ detalhe) → notas.
5. **Polish**: `escola.css`, estados vazios, mensagens PT-BR, quickstart walkthrough.

## Constitution Re-check (pós-design)

Todos os gates permanecem aprovados após definir contratos UI/API e decisão de servir `front/` via Spring Boot sem novos endpoints agregados.
