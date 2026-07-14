# Research: Frontend de Gestão Escolar

**Feature**: `001-frontend-gestao` | **Date**: 2026-07-13

## 1. Servir arquivos estáticos do `front/`

**Decision**: Configurar Spring Boot (`WebMvcConfigurer`) para expor `front/` na mesma origem da API (porta 8080), com `fetch` usando caminhos relativos (ex.: `/professores`).

**Rationale**: Elimina CORS em desenvolvimento e produção; um único comando (`mvn spring-boot:run`) sobe API + UI. Controllers REST têm precedência sobre recursos estáticos — rotas `/professores`, `/alunos`, etc. não conflitam com `professores.html`.

**Alternatives considered**:
- Servidor separado (live-server) + CORS no backend — rejeitado por exigir dois processos e configuração extra.
- Copiar `front/` para `src/main/resources/static/` — rejeitado por duplicar árvore e afastar código UI da pasta definida na constituição.

## 2. Cliente HTTP no frontend

**Decision**: Módulo `front/js/api.js` com `fetch`, JSON e tratamento padronizado de `ApiErrorResponse` (`{ "erro": "..." }`).

**Rationale**: Nativo, sem dependências além das já previstas (jQuery opcional para modais/DataTables). Centraliza base URL (vazia = mesma origem) e mensagens de erro em português.

**Alternatives considered**:
- jQuery `$.ajax` em cada página — rejeitado por duplicação.
- Axios — rejeitado (nova dependência, viola YAGNI).

## 3. Listagens (FR-016)

**Decision**: DataTables (já presente em `vendor/datatables/` do exemplo SB Admin 2) em todas as páginas de listagem.

**Rationale**: Atende busca, ordenação e paginação; referência direta em `tables.html`.

**Alternatives considered**:
- Tabela HTML simples — rejeitado por não escalar com FR-016.
- Paginação server-side — rejeitado (API não pagina; volume escolar é baixo).

## 4. Gráfico do dashboard (FR-003)

**Decision**: Chart.js via `vendor/chart.js/` do exemplo; gráfico de barras com faixas de média (0–2, 2–4, 4–6, 6–8, 8–10) calculadas no cliente.

**Rationale**: Alinha com `charts.html`; agrega dados chamando `GET /alunos` e, para cada aluno, `GET /alunos/{id}/media` (tratar 400 como aluno sem notas). Se nenhum aluno tiver média, exibir placeholder "Sem dados de desempenho ainda".

**Alternatives considered**:
- Endpoint agregado no backend — rejeitado (fora do escopo; spec espelha API existente).
- Gráfico de pizza por entidade — rejeitado (clarificação pediu distribuição de médias).

## 5. Enriquecimento de nomes nas listagens

**Decision**: Join no cliente: matérias/notas exibem nome do professor/aluno/matrícula resolvendo IDs via cache em memória após `GET` das listas relacionadas.

**Rationale**: API retorna `professorId`, `alunoId`, `materiaId` sem expandir relações; evita alterar backend.

**Alternatives considered**:
- Alterar DTOs de resposta — rejeitado (escopo frontend-only).

## 6. Layout compartilhado e modais

**Decision**:
- Sidebar/topbar copiados de `blank.html`, menu Escola em português, item ativo por página.
- Modais Bootstrap 4 (padrão `buttons.html` / componentes do tema) acionados por botão "Novo".
- Página `aluno-detalhe.html` com query string `?id={alunoId}`.

**Rationale**: Atende clarificações (modal + página dedicada de detalhe) e princípio VI da constituição.

**Alternatives considered**:
- SPA com roteador — rejeitado pela constituição.
- Formulário inline no topo — rejeitado na clarificação (opção C modal).

## 7. Média indisponível (aluno sem notas)

**Decision**: Na página de detalhe, chamar `GET /alunos/{id}/notas`; se lista vazia, não chamar `/media` e exibir média "Indisponível". Se `/media` retornar 400, tratar igualmente sem expor JSON de erro ao usuário.

**Rationale**: Implementa clarificação Q5 e evita dependência de mensagem de erro do backend.

## 8. Assets `vendor/`

**Decision**: Copiar `css/`, `js/`, `vendor/` necessários de `front/startbootstrap-sb-admin-2-gh-pages/` para `front/` (referência permanece intocada).

**Rationale**: Constituição proíbe editar pasta de exemplo; paths relativos funcionam em `front/index.html`.

## 9. Testes

**Decision**: Validação manual via `quickstart.md`; backend existente mantém `mvn clean test` verde. Opcional: teste MockMvc verificando registro do resource handler (tarefa de polish, não bloqueante).

**Rationale**: Constituição exige testes automatizados para backend; UI validada manualmente conforme fluxo de desenvolvimento v1.1.0.
