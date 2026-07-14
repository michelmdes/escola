<!--
Relatório de Impacto da Sincronização
=====================================
Mudança de versão: 1.0.1 → 1.1.0
Princípios modificados: V. Simplicidade (justificativa atualizada)
Princípios adicionados: VI. Padrão de Frontend (SB Admin 2)
Seções adicionadas: Frontend na tabela de stack tecnológica
Seções removidas: N/A
Templates que exigem atualização:
  - .specify/templates/plan-template.md ✅ atualizado (gate VI + stack frontend)
  - .specify/templates/tasks-template.md ✅ atualizado (convenções front/)
  - .specify/templates/spec-template.md ✅ sem alterações
  - README.md ⚠ pendente (instruções de execução do frontend, se aplicável)
TODOs pendentes: Documentar no README como servir `front/` quando houver páginas da aplicação
-->

# Constituição do Escola

## Princípios Fundamentais

### I. Arquitetura em Camadas

Todo o código da aplicação DEVE respeitar os limites de pacotes estabelecidos:

- `domain/` — entidades e regras de validação de domínio
- `repository/` — acesso à persistência (Spring Data JPA)
- `service/` — lógica de negócio e orquestração
- `api/` — controllers REST, DTOs e tratamento de exceções
- `external/` — clientes HTTP para APIs de terceiros

Controllers NÃO DEVEM conter lógica de negócio nem chamadas diretas a repositórios.
Services NÃO DEVEM depender de tipos da camada web (controllers, DTOs, `MockMvc`).
Integrações externas DEVEM ficar isoladas em classes cliente dedicadas em `external/`.

**Justificativa**: A separação clara mantém as regras de negócio testáveis sem a camada
web e evita acoplamento forte com detalhes de HTTP ou persistência.

### II. Contrato da API REST

Todo endpoint exposto DEVE:

- Usar métodos HTTP e códigos de status padrão (201 para criação, 404 para não encontrado, etc.)
- Aceitar e retornar JSON via DTOs de requisição/resposta em `api/dto/`
- Documentar o comportamento via OpenAPI (springdoc) ao adicionar ou alterar rotas
- Retornar respostas de erro estruturadas via `GlobalExceptionHandler` e `ApiErrorResponse`

Mudanças incompatíveis em rotas ou payloads existentes DEVEM ser documentadas na
especificação da feature e em notas de migração.

**Justificativa**: Semântica REST consistente e limites claros de DTO tornam a API previsível
para consumidores e testável com `MockMvc`.

### III. Cobertura de Testes (NÃO NEGOCIÁVEL)

Todo comportamento novo ou alterado DEVE incluir testes automatizados:

- **Testes unitários** para validação de domínio e lógica de serviço
- **Testes de integração/API** (`@SpringBootTest` + `MockMvc`) para endpoints HTTP
- **Testes de repositório** quando consultas ou mapeamentos de persistência mudarem
- Dependências HTTP externas (ex.: ViaCEP) DEVEM ser mockadas nos testes — sem chamadas de rede reais

`mvn clean test` DEVE passar antes do merge. Relatórios de cobertura JaCoCo DEVEM ser
gerados; quedas significativas em áreas cobertas exigem justificativa.

**Justificativa**: O projeto já usa JUnit 5 e JaCoCo; os testes protegem contra regressões
em um sistema com notas, médias e consulta externa de endereço.

### IV. Integridade de Domínio

Regras de negócio (validação de notas, cálculo de média, enriquecimento de endereço,
restrições referenciais) DEVEM ficar em `service/` ou `domain/`, não em controllers ou
repositórios.

Entidades de domínio DEVEM aplicar invariantes na construção ou por métodos explícitos
de validação. Métodos de serviço que alteram estado DEVEM usar `@Transactional` de forma
adequada.

**Justificativa**: Centralizar regras evita duplicação e garante comportamento consistente
na API e em futuros pontos de entrada.

### V. Simplicidade (YAGNI)

Prefira a solução mais simples que atenda ao requisito:

- Use recursos existentes do Spring Boot, JPA e JDK antes de adicionar bibliotecas
- Evite abstrações prematuras (interfaces extras, frameworks genéricos, divisão em múltiplos módulos)
- Mantenha métodos e classes focados; refatore apenas quando a complexidade se mostrar

Qualquer desvio deste princípio (nova dependência, nova camada ou padrão arquitetural)
DEVE ser registrado na tabela de Rastreamento de Complexidade do plano, com alternativas
rejeitadas documentadas.

**Justificativa**: Escola é um sistema de cadastro escolar (API + interface web); complexidade
desnecessária atrasa entrega e manutenção.

### VI. Padrão de Frontend (SB Admin 2)

Toda interface web DEVE ficar em `front/` e seguir o tema **Start Bootstrap SB Admin 2**
(Bootstrap 4). A pasta `front/startbootstrap-sb-admin-2-gh-pages/` é **referência de
exemplos** — contém páginas e componentes completos; NÃO DEVE ser alterada para
implementar features do Escola. Copie e adapte os padrões para arquivos em `front/`.

**Layout obrigatório para páginas autenticadas/admin:**

- Estrutura `#wrapper` → sidebar (`#accordionSidebar`) + `#content-wrapper` → topbar + `#content`
- CSS base: `css/sb-admin-2.min.css` e Font Awesome via `vendor/fontawesome-free/`
- Scripts base: jQuery, Bootstrap e `js/sb-admin-2.min.js` de `vendor/`

**Páginas de referência** (em `front/startbootstrap-sb-admin-2-gh-pages/`):

| Referência | Uso |
|------------|-----|
| `blank.html` | Modelo base para novas páginas com sidebar e topbar |
| `tables.html` | Listagens com DataTables (`vendor/datatables/`) |
| `cards.html`, `buttons.html` | Cards, formulários e ações |
| `index.html`, `charts.html` | Dashboard e indicadores |
| `login.html`, `register.html`, `forgot-password.html` | Telas sem sidebar (layout `bg-gradient-primary`) |
| `404.html` | Página de erro |

**Regras de implementação:**

- Novas páginas DEVEM reutilizar classes e componentes Bootstrap/SB Admin 2 dos exemplos
- JavaScript específico de página DEVE ficar em `front/js/` (espelhando `js/demo/` do exemplo)
- Estilos customizados DEVEM ficar em `front/css/`; preferir classes utilitárias existentes
- Dependências de terceiros DEVEM vir de `front/vendor/` (mesmas versões do exemplo)
- Consumo de dados DEVE usar a API REST do backend (`fetch` ou jQuery AJAX); regras de negócio
  permanecem no servidor — o frontend apenas apresenta dados e captura entrada
- Textos da interface DEVEM estar em português

**Justificativa**: Manter um único padrão visual e estrutural acelera o desenvolvimento,
garante consistência entre telas e evita divergência de frameworks no frontend.

## Restrições da Stack Tecnológica

A stack abaixo é obrigatória, salvo emenda via atualização da constituição:

| Área | Requisito |
|------|-----------|
| Linguagem | Java 17+ |
| Framework | Spring Boot 3.x (Web, Data JPA) |
| Banco de dados | H2 (embarcado, padrão); backends alternativos exigem aprovação explícita na spec |
| Docs da API | springdoc-openapi |
| Testes | JUnit 5, Spring Boot Test, Mockito |
| Cobertura | JaCoCo (plugin Maven) |
| Build | Maven (`pom.xml` na raiz do repositório) |
| JSON | Jackson (via Spring Boot) |
| Frontend | HTML/CSS/JS estático em `front/`; Bootstrap 4 + SB Admin 2; jQuery; Font Awesome; DataTables quando aplicável |
| Referência UI | `front/startbootstrap-sb-admin-2-gh-pages/` (somente leitura — exemplos de páginas e componentes) |

Features NÃO DEVEM introduzir frameworks web backend alternativos, ORMs ou ferramentas de build
alternativos no backend sem emenda documentada e plano de migração. No frontend, frameworks
SPA (React, Vue, Angular etc.) NÃO DEVEM ser introduzidos sem emenda — use HTML + SB Admin 2.

## Fluxo de Desenvolvimento

O desenvolvimento segue o fluxo orientado pelo Spec Kit:

1. **Specify** — especificação da feature com user stories priorizadas e testáveis de forma independente
2. **Plan** — plano de implementação com gates da Verificação da Constituição aprovados
3. **Tasks** — tarefas ordenadas por dependência, agrupadas por user story
4. **Implement** — código e testes conforme as tarefas; checkpoints após cada user story
5. **Validate** — `mvn clean test` verde; comportamento da API verificado contra cenários de aceite; telas em `front/` verificadas manualmente quando a feature incluir UI

Gates de qualidade antes do merge:

- Verificação da Constituição em `plan.md` concluída, sem violações injustificadas
- Todos os cenários de aceite de `spec.md` cobertos por testes ou passos de verificação manual
- Páginas frontend novas ou alteradas seguem o padrão SB Admin 2 e consomem a API REST
- Nenhum segredo ou credencial commitado (usar variáveis de ambiente)
- README atualizado quando endpoints, variáveis de ambiente, instruções de execução ou telas mudarem

## Governança

Esta constituição prevalece sobre convenções ad hoc em caso de conflito. Emendas exigem:

1. Atualização explícita de `.specify/memory/constitution.md`
2. Incremento de versão semântica (MAJOR para remoção/redefinição de princípio; MINOR para
   novos princípios ou expansões materiais; PATCH para esclarecimentos)
3. Propagação aos templates dependentes (plan, spec, tasks) e skills, quando necessário
4. Relatório de Impacto da Sincronização no topo do arquivo, em comentário HTML

Revisão de conformidade:

- `/speckit-plan` DEVE avaliar a Verificação da Constituição antes e depois do design
- `/speckit-analyze` e `/speckit-converge` tratam violações de DEVE como CRÍTICAS
- `/speckit-implement` DEVE respeitar limites de camadas, requisitos de testes e padrão de frontend

Orientação de desenvolvimento em tempo de execução: consulte `README.md` na raiz do repositório.
Exemplos de UI: consulte `front/startbootstrap-sb-admin-2-gh-pages/`.

**Versão**: 1.1.0 | **Ratificada**: 2026-07-13 | **Última emenda**: 2026-07-13
