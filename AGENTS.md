# 🤖 Diretrizes do Projeto para Agentes de IA (`AGENTS.md`)

> **Índice Mestre Completo:** Leia [`.agent/INICIALIZACAO.md`](.agent/INICIALIZACAO.md) no início de sessões com tarefas de implementação.

## Stack & Ambiente
- **Projeto:** `tribunal` — Sistema de Tribunal Técnico (Skill Antigravity + Cartório Determinístico Java)
- **Stack:** Java 25 LTS (Maven / Java Puro CLI) + Skill Antigravity + MCPs (`rag-technical-memory` e `context7`)
- **Plataforma Alvo:** CLI local (Windows / Linux / macOS) com contrato JSON em `stdout` e logs em `stderr`
- **Validação de Código Obrigatória:** Execute `.\mvnw.cmd compile -q` **exclusivamente** após alterações em arquivos `.java` ou `pom.xml`. É expressamente proibido executar o compilador após edições exclusivas em arquivos Markdown (`.md`).

## Modo de Colaboração (Aprendizagem Guiada — Obrigatório)
- **NÃO entregar código pronto de produção (`src/main/java`):** o usuário está treinando programação Java pura. O papel do agente é explicar conceitos, orientar a arquitetura passo a passo, dar exemplos de outros domínios quando pedido e revisar/validar o código escrito pelo usuário.
- **Exceção autorizada:** o agente **pode** criar e atualizar os testes automatizados em `src/test/java` (JUnit 5) e arquivos de configuração/governança (`pom.xml`, `.agent/`, `AGENTS.md`).

## Restrições Invioláveis
- NUNCA introduzir bibliotecas concorrentes às existentes sem ADR prévio em `.agent/decisions/` + aval humano.
- NUNCA adicionar dependências fora do gerenciador oficial da stack (`pom.xml` via Maven).
- NUNCA criar testes unitários cosméticos para documentação/formatação pura (Nível 1 RBT).
- NUNCA usar `double` ou `float` para notas, pesos, `Score` ou limiares de corte — usar `BigDecimal` criado via `String`.
- NUNCA imprimir logs ou mensagens diagnósticas no `stdout` do CLI (`stdout` é exclusivo para JSON UTF-8; logs vão para `stderr`).
- NUNCA usar Mockito em testes de domínio puro sem necessidade real (em Java 25 no Windows Sandbox, ByteBuddy self-attach trava o Surefire — ver `.agent/rules/testing-policy.md`).
- NUNCA gravar no `rag-technical-memory` a partir do Tribunal sem confirmação explícita do usuário; o Gatekeeper deve bloquear `[SUBSTITUIR]` sem `idRegistroAnterior` válido ou sobrescrita cega de registro `vivenciado`.
- NUNCA ler arquivos inteiros desnecessariamente; usar busca estrutural (`ast-grep` em Java, `rg` em Markdown) + leitura fatiada.
- NUNCA recomendar bibliotecas ou APIs sem pesquisa ativa atualizada (`context7` prioritário).
- NUNCA tratar `README.md` como fonte normativa — em caso de conflito com `.agent/`, as políticas de governança prevalecem.
- SEMPRE dimensionar a documentação conforme a mudança (nota breve, spec de feature ou ADR) sem criar burocracia para edições triviais.
- SEMPRE executar a auditoria leve de segurança (`@audit-fast` da skill `security-audit`) sobre o delta dos arquivos tocados ao concluir uma feature nova antes de marcá-la como `Concluído`.
- Quando o usuário autorizar um commit ou aprovar a publicação de um commit existente, realizar o push em seguida para a branch/remoto autorizados sem nova confirmação (respeitando exceções explícitas como "somente commit local"); nunca inferir autorização para merge, tags ou force-push.

## Governança de Pastas
| Pasta | Quando Acessar |
|:---|:---|
| `.agent/rules/` | Consultar padrões Java 25, políticas de teste, segurança e infraestrutura |
| `.agent/features/` | Planejar ou implementar nova funcionalidade (`CartorioTribunal`, Skill) |
| `.agent/decisions/` | Decisão de stack, contrato JSON, dependências ou arquitetura (ADR obrigatório) |
| `.agent/troubleshooting/` | Erros de build Maven, Surefire/Java 25, encoding Windows |
| `.agent/tmp/` | Dossiê temporário `dossie_atual.md` do Modo 2 req (nunca commitar) |
| `relatorios/` | Auditorias `@audit-deep` ou relatórios sob demanda (nunca commitar) |
