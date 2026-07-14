# Quickstart: Validar Frontend de Gestão Escolar

**Feature**: `001-frontend-gestao` | **Date**: 2026-07-13

Guia de validação manual end-to-end. Detalhes de contrato: [ui-pages.md](./contracts/ui-pages.md), [api-consumption.md](./contracts/api-consumption.md).

## Pré-requisitos

- Java 17+
- Maven 3.6+
- Navegador moderno (Chrome/Edge/Firefox)
- Backend + frontend implementados conforme `plan.md`

## Subir o sistema

```bash
cd escola
mvn spring-boot:run
```

Abrir: **http://localhost:8080/index.html**

Verificar API: **http://localhost:8080/health** → `{"status":"ok"}`

## Cenário 1 — Dashboard (US1)

1. Abrir `index.html`.
2. **Esperado**: sidebar Escola, 4 cards (professores, alunos, matérias, notas) com totais ≥ 0.
3. **Esperado**: área de gráfico visível; se sem notas no sistema, texto "Sem dados de desempenho ainda".
4. Clicar cada item do menu → páginas carregam sem erro 404.

## Cenário 2 — Professores (US2)

1. Abrir `professores.html`.
2. Clicar **Novo** → modal abre.
3. Cadastrar: nome `Ana Silva`, email `ana@escola.com`, especialidade `Matemática`.
4. **Esperado**: modal fecha, professor na tabela, mensagem de sucesso.
5. Tentar cadastrar sem nome → validação impede envio.

## Cenário 3 — Matérias (US3)

1. Abrir `materias.html`.
2. **Novo** → selecionar professor Ana, nome `Álgebra`, carga `80`.
3. **Esperado**: matéria listada com nome do professor (não só ID).
4. Tentar carga horária `0` → erro compreensível.

## Cenário 4 — Alunos (US4)

1. Abrir `alunos.html`.
2. **Novo** → cadastrar com CEP válido (ex. `01310100`).
3. **Esperado**: após salvar, endereço visível ou refletido ao reconsultar.
4. Cadastrar com CEP inválido → aviso de endereço incompleto, cadastro OK.
5. Clicar **Ver** → `aluno-detalhe.html?id=...` com dados do aluno.
6. Aluno sem notas → "Sem notas registradas", média "Indisponível".

## Cenário 5 — Notas (US5)

1. Abrir `notas.html`.
2. **Novo** → selecionar aluno e matéria, valor `8.5`.
3. **Esperado**: nota na tabela com nomes resolvidos.
4. Valor `11` → erro de validação.
5. Voltar ao detalhe do aluno → notas e média atualizadas.

## Cenário 6 — Dashboard com dados (US1 gráfico)

1. Após registrar notas para ≥ 2 alunos, recarregar `index.html`.
2. **Esperado**: gráfico de barras com distribuição de médias por faixa.

## Cenário 7 — Estados de erro

1. Parar o backend, recarregar qualquer página.
2. **Esperado**: mensagem amigável de conexão, sem stack trace.

## Checklist rápido

- [ ] Todas as telas em português
- [ ] Layout sidebar/topbar consistente
- [ ] Modais "Novo" funcionam nas 4 entidades
- [ ] DataTables com busca/ordenação
- [ ] Detalhe do aluno via botão Ver
- [ ] Gráfico ou placeholder no dashboard
- [ ] `mvn clean test` verde (backend)

## Próximo passo

Executar `/speckit-tasks` para gerar `tasks.md` e iniciar implementação com `/speckit-implement`.
