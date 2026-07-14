# Feature Specification: Frontend de Gestão Escolar

**Feature Branch**: `001-frontend-gestao`

**Created**: 2026-07-13

**Status**: Draft

**Input**: User description: "Gere todo o frontend do projeto, com base nos exemplos front/startbootstrap-sb-admin-2-gh-pages/. Páginas de gerenciamento de: Matérias, Professores, Alunos, Notas, Dashboards que achar necessário"

## Clarifications

### Session 2026-07-13

- Q: O que fazer quando o CEP informado no cadastro de aluno não é encontrado? → A: Permitir cadastro normalmente; exibir aviso de que o CEP não foi encontrado e o endereço ficou incompleto.
- Q: Como o administrador acessa o detalhe do aluno (notas e média)? → A: Página dedicada de detalhe, navegando a partir da linha ou botão "Ver" na tabela de alunos.
- Q: Onde ficam os formulários de cadastro (professores, matérias, alunos, notas)? → A: Modal aberto por botão "Novo" na página de listagem de cada entidade.
- Q: Qual conteúdo adicional o dashboard deve exibir além dos contadores? → A: Cards com totais + gráfico de desempenho (ex.: distribuição de médias dos alunos).
- Q: Como exibir detalhe de aluno sem notas registradas? → A: Exibir "Sem notas registradas" na seção de notas e média como "Indisponível", sem erro técnico.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Dashboard e Navegação (Priority: P1)

Como administrador escolar, quero acessar um painel inicial com visão geral da escola e
menu lateral para todas as áreas, para orientar-me rapidamente e chegar a qualquer
funcionalidade com poucos cliques.

**Why this priority**: O dashboard e a navegação são a base da interface; sem eles, as
demais telas ficam isoladas e difíceis de usar. Entrega valor imediato como ponto de
entrada do sistema.

**Independent Test**: Abrir a página inicial, verificar totais agregados, visualizar gráfico
de desempenho e navegar pelo menu até cada seção sem erro.

**Acceptance Scenarios**:

1. **Given** o sistema está acessível, **When** o administrador abre a página inicial,
   **Then** vê cards ou indicadores com totais de professores, alunos, matérias e notas
   cadastrados.
2. **Given** existem alunos com notas registradas, **When** o administrador visualiza o
   dashboard, **Then** vê um gráfico de desempenho com a distribuição das médias dos alunos.
3. **Given** o administrador está no dashboard, **When** clica em um item do menu lateral
   (Professores, Alunos, Matérias ou Notas), **Then** é direcionado à página correspondente.
4. **Given** o administrador está em qualquer página interna, **When** observa o layout,
   **Then** vê sidebar, topbar e área de conteúdo consistentes em todas as telas.

---

### User Story 2 - Gerenciar Professores (Priority: P2)

Como administrador escolar, quero listar e cadastrar professores, para manter o corpo
docente atualizado antes de vincular matérias.

**Why this priority**: Professores são pré-requisito para cadastro de matérias; devem ser
gerenciados antes das demais entidades dependentes.

**Independent Test**: Acessar a página de professores, visualizar a lista existente,
cadastrar um novo professor e confirmar que ele aparece na listagem.

**Acceptance Scenarios**:

1. **Given** existem professores cadastrados, **When** o administrador abre a página de
   professores, **Then** vê uma tabela com nome, e-mail e especialidade de cada um.
2. **Given** o administrador está na página de professores, **When** clica em "Novo",
   preenche nome, e-mail e especialidade no modal e confirma, **Then** o novo professor
   aparece na listagem, o modal fecha e uma mensagem de sucesso é exibida.
3. **Given** o administrador tenta cadastrar sem nome ou e-mail, **When** submete o
   formulário, **Then** vê mensagem clara de validação e o cadastro não é concluído.

---

### User Story 3 - Gerenciar Matérias (Priority: P3)

Como administrador escolar, quero listar e cadastrar matérias vinculadas a um professor,
para organizar a grade curricular.

**Why this priority**: Matérias dependem de professores já cadastrados e são necessárias
antes de registrar notas por disciplina.

**Independent Test**: Cadastrar uma matéria selecionando professor, nome e carga horária;
verificar exibição na listagem com dados do professor associado.

**Acceptance Scenarios**:

1. **Given** existem matérias cadastradas, **When** o administrador abre a página de
   matérias, **Then** vê tabela com nome, carga horária e professor responsável.
2. **Given** há professores cadastrados, **When** o administrador clica em "Novo" e
   preenche o modal de nova matéria, **Then** pode selecionar o professor em uma lista
   e confirmar o cadastro com sucesso.
3. **Given** o administrador informa carga horária inválida (zero ou negativa), **When**
   submete o formulário, **Then** recebe feedback de erro compreensível.

---

### User Story 4 - Gerenciar Alunos (Priority: P4)

Como administrador escolar, quero listar e cadastrar alunos, consultar suas notas e
média, para acompanhar o desempenho acadêmico de cada estudante.

**Why this priority**: Alunos são centrais ao propósito do sistema; a consulta de média
e notas agrega valor além do simples cadastro.

**Independent Test**: Cadastrar aluno com CEP, ver endereço preenchido automaticamente,
abrir detalhe do aluno e visualizar notas e média.

**Acceptance Scenarios**:

1. **Given** existem alunos cadastrados, **When** o administrador abre a página de
   alunos, **Then** vê tabela com nome, e-mail, matrícula e cidade.
2. **Given** o administrador clica em "Novo" na página de alunos, **When** preenche
   cadastro com CEP válido e confirma, **Then** logradouro, cidade e UF são exibidos
   no modal após enriquecimento automático de endereço.
3. **Given** o administrador informa CEP não encontrado no modal de cadastro,
   **When** confirma o cadastro, **Then** o aluno é cadastrado com sucesso e o sistema
   exibe aviso de que o endereço não pôde ser preenchido automaticamente.
4. **Given** um aluno possui notas registradas, **When** o administrador clica em "Ver"
   (ou equivalente) na linha da tabela de alunos, **Then** é direcionado a uma página
   dedicada com dados do aluno, lista de notas por matéria e média geral.
5. **Given** um aluno não possui notas registradas, **When** o administrador acessa a
   página de detalhe, **Then** vê mensagem "Sem notas registradas" e média exibida como
   "Indisponível", sem mensagem de erro técnico.
6. **Given** campos obrigatórios (nome, e-mail, matrícula) estão vazios, **When** o
   administrador submete o formulário, **Then** vê mensagens de validação.

---

### User Story 5 - Gerenciar Notas (Priority: P5)

Como administrador escolar, quero listar e registrar notas vinculando aluno e matéria,
para manter o histórico acadêmico atualizado.

**Why this priority**: Notas dependem de alunos e matérias já cadastrados; fecham o ciclo
operacional do sistema.

**Independent Test**: Registrar uma nota selecionando aluno e matéria, informar valor
entre 0 e 10, e verificar aparição na listagem geral de notas.

**Acceptance Scenarios**:

1. **Given** existem notas registradas, **When** o administrador abre a página de notas,
   **Then** vê tabela com aluno, matéria e valor da nota.
2. **Given** há alunos e matérias cadastrados, **When** o administrador clica em "Novo",
   preenche o modal e registra nota com valor válido, **Then** a nota aparece na
   listagem com confirmação de sucesso e o modal fecha.
3. **Given** o administrador informa nota fora do intervalo 0–10, **When** submete,
   **Then** recebe mensagem de erro e o registro não é concluído.

---

### Edge Cases

- O que acontece quando a API está indisponível ou retorna erro? O usuário deve ver
  mensagem amigável em português, sem tela em branco ou erro técnico exposto.
- Como o sistema se comporta quando não há registros (lista vazia)? Exibir estado vazio
  claro com botão "Novo" que abre o modal de cadastro correspondente.
- O que acontece quando o CEP informado no cadastro de aluno não é encontrado? O
  cadastro DEVE ser concluído normalmente; o sistema exibe aviso de que o CEP não foi
  encontrado e o endereço permanece incompleto (sem logradouro, cidade ou UF preenchidos
  automaticamente).
- Como tratar e-mail ou matrícula duplicados? Exibir mensagem de conflito retornada pelo
  sistema de forma compreensível.
- O que acontece ao tentar cadastrar matéria sem professores existentes? Orientar o
  usuário a cadastrar um professor primeiro.
- O que acontece no dashboard quando não há notas suficientes para o gráfico? Exibir
  cards de totais normalmente e mensagem informativa no lugar do gráfico (ex.: "Sem dados
  de desempenho ainda").
- O que acontece na página de detalhe de aluno sem notas? Exibir "Sem notas registradas"
  na listagem de notas e média como "Indisponível"; não expor erro técnico ao usuário.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: O sistema DEVE exibir interface web em português para gestão escolar.
- **FR-002**: O sistema DEVE apresentar layout administrativo consistente (menu lateral,
  barra superior e área de conteúdo) em todas as páginas internas.
- **FR-003**: O sistema DEVE exibir dashboard com totais de professores, alunos,
  matérias e notas cadastrados, além de gráfico de desempenho com distribuição das médias
  dos alunos quando houver dados disponíveis.
- **FR-004**: O sistema DEVE permitir listar todos os professores com nome, e-mail e
  especialidade.
- **FR-005**: O sistema DEVE permitir cadastrar professor informando nome, e-mail e
  especialidade.
- **FR-006**: O sistema DEVE permitir listar todas as matérias com nome, carga horária
  e professor responsável.
- **FR-007**: O sistema DEVE permitir cadastrar matéria selecionando professor, nome e
  carga horária positiva.
- **FR-008**: O sistema DEVE permitir listar todos os alunos com dados principais de
  identificação e endereço quando disponível.
- **FR-009**: O sistema DEVE permitir cadastrar aluno com nome, e-mail, matrícula e
  CEP opcional para enriquecimento de endereço; se o CEP não for encontrado, o cadastro
  DEVE prosseguir com aviso visual de endereço incompleto.
- **FR-010**: O sistema DEVE permitir consultar, em página dedicada de detalhe do aluno
  (acessível a partir da listagem), suas notas por matéria e média geral; quando o aluno
  não tiver notas, exibir "Sem notas registradas" e média "Indisponível" sem erro técnico.
- **FR-011**: O sistema DEVE permitir listar todas as notas com aluno, matéria e valor.
- **FR-012**: O sistema DEVE permitir registrar nota vinculando aluno, matéria e valor
  entre 0 e 10.
- **FR-013**: O sistema DEVE validar campos obrigatórios nos formulários antes de
  enviar dados ao servidor.
- **FR-014**: O sistema DEVE exibir mensagens de erro e sucesso compreensíveis em
  português quando operações falharem ou forem concluídas.
- **FR-015**: O sistema DEVE exibir estado vazio informativo quando não houver registros
  em uma listagem.
- **FR-016**: Listagens com volume significativo de dados DEVEM permitir busca,
  ordenação ou paginação para facilitar localização de registros.
- **FR-017**: O sistema DEVE seguir o padrão visual e de componentes definido nos
  exemplos de referência do projeto (tema administrativo SB Admin 2).
- **FR-018**: Cadastros de professor, matéria, aluno e nota DEVEM ser feitos via modal
  aberto pelo botão "Novo" na respectiva página de listagem; após sucesso, o modal fecha
  e a tabela é atualizada.

### Key Entities

- **Professor**: Docente com nome, e-mail e especialidade; responsável por uma ou mais
  matérias.
- **Matéria**: Disciplina com nome, carga horária e vínculo obrigatório a um professor.
- **Aluno**: Estudante com nome, e-mail, matrícula e endereço (CEP, logradouro, cidade,
  UF) quando disponível.
- **Nota**: Avaliação de um aluno em uma matéria, com valor numérico de 0 a 10.
- **Dashboard**: Visão agregada com contadores, gráfico de distribuição de médias dos
  alunos e acesso rápido às áreas de gestão via menu lateral.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Administradores concluem o cadastro de professor, aluno, matéria ou nota
  em menos de 2 minutos cada, sem assistência técnica.
- **SC-002**: 100% das operações de listagem e cadastro disponíveis na API correspondem
  a uma tela ou fluxo acessível na interface.
- **SC-003**: Em teste com usuário representativo, pelo menos 90% das tarefas principais
  (navegar, listar, cadastrar, consultar média) são concluídas na primeira tentativa.
- **SC-004**: Todas as páginas internas mantêm navegação e identidade visual consistentes,
  verificáveis por revisão side-by-side entre telas.
- **SC-005**: Mensagens de erro de validação e falha de operação são compreendidas sem
  conhecimento técnico em 100% dos cenários de teste documentados.

## Assumptions

- Usuário-alvo é administrador ou secretário escolar com acesso interno; não há
  autenticação ou controle de perfis nesta versão (API sem login).
- Operações disponíveis espelham a API existente: listagem, consulta por identificador
  e cadastro; edição e exclusão ficam fora do escopo até a API oferecer esses endpoints.
- A interface consome os dados já persistidos pelo backend; regras de negócio (validação
  de nota, cálculo de média, enriquecimento por CEP) permanecem no servidor.
- Textos, labels, botões e mensagens serão em português brasileiro.
- O padrão visual segue os exemplos em `front/startbootstrap-sb-admin-2-gh-pages/`;
  a implementação ficará em `front/` sem alterar a pasta de referência.
- Backend disponível na mesma origem ou com endereço configurável para consumo dos dados.
- Responsividade básica para desktop e tablet é desejável, herdada do tema de referência;
  mobile não é foco principal desta entrega.
