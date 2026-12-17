# Feature: Cartório Determinístico CLI (`CartorioTribunal`)

- **Data de Registro:** 2026-12-17
- **Status:** `Em Andamento`
- **Classificação de Risco (RBT):** `Nível 3 (Crítico — Contrato CLI / Cálculo Ponderado / Veto RAG vs. Context7 / Gatekeeper)`
- **Comando de Validação:** `.\mvnw.cmd test -q`
- **Modo de Desenvolvimento:** Aprendizagem Guiada (usuário implementa `src/main/java`; agente orienta, revisa e automatiza testes em `src/test/java`)

---

## 1. Visão Geral
Implementar em Java 25 Puro o motor determinístico `CartorioTribunal` e sua interface CLI (Picocli + Jackson) para receber os insumos estruturados da LLM (notas `0–10`, flags de evidência e proposta de memória), aplicar a fórmula ponderada em `BigDecimal`, o veto RAG vs. Context7, a tabela de corte e o Gatekeeper de Memória, emitindo um JSON UTF-8 limpo no `stdout`.

## 2. Não-Objetivos (Non-Goals)
- Não expor servidor HTTP/REST nem usar Spring Boot.
- Não chamar MCPs (`rag-technical-memory` / `context7`) diretamente de dentro do Java (quem orquestra MCPs é a Skill do Antigravity).
- Não persistir banco de dados local nem histórico em disco.
- Não usar `double`/`float` em notas, pesos ou score; não usar Mockito em testes de domínio puro.

## 3. Contratos e Estrutura Atual (`br.tribunal`)
| Camada / Pacote | Arquivos | Status |
|:---|:---|:---|
| `br.tribunal.domain` | `Veredito` (`APROVADO_COM_RESTRICOES`), `AcaoMemoria` | Concluído |
| `br.tribunal.domain.dtos` | `NotasCriterios`, `FlagsEvidencias`, `PropostaMemoria` (`isAcao(AcaoMemoria)`), `JulgamentoInput`, `VereditoOutput`, `DecisaoMemoria` (*Static Factory Methods* `autorizar`/`bloquear`) | Concluído |
| `br.tribunal.service` | `GateKeeperMemoria` (4 portões: `null`, `MANTER`, schema mínimo, `SUBSTITUIR` referência/vivenciado) | Concluído |
| `src/test/java/br/tribunal/` | `DtosContratoTest` + `GateKeeperMemoriaTest` (24 testes JUnit 5) | Concluído (verde) |
| `br.tribunal.service` | `CartorioTribunal` (fórmula `BigDecimal`, tabela de corte, veto RAG vs. Context7; DIP por construtor recebendo `GateKeeperMemoria`) | **Micro-etapa Atual (2.3)** |
| `br.tribunal.cli` | Entrypoint Picocli + Jackson (`--input`/`stdin`, JSON em `stdout`, SLF4J em `stderr`) | Planejado (Fase 3) |

## 4. Regras Determinísticas (Fase 2)
1. **Fórmula Ponderada (`BigDecimal`, escala 2, `RoundingMode.HALF_UP`):**
   - `Score = (escopo * 0.30) + (risco * 0.30) + (custo * 0.20) + (maturidade * 0.20)`
2. **Tabela de Corte + Veto RAG vs. Context7:**
   - Se `!evidenciaForte` (sem RAG nem doc forte) → `ADIAR_POC`.
   - Caso contrário:
     - `Score >= 7.50` → `APROVADO`
     - `5.00 <= Score < 7.50` → `APROVADO_COM_RESTRICOES` *(ou `APROVADO_COM_CONDICOES`, conforme `Veredito.java`)*
     - `Score < 5.00` → `REPROVADO`
   - **Veto de Trava de Ambiente:** se `ambienteAtivo == true && documentacaoAtiva == false` (trava ativa no RAG não corrigida no Context7), **proíbe `APROVADO`** → rebaixa para `APROVADO_COM_RESTRICOES` (mantendo `REPROVADO` ou `ADIAR_POC` se já forem mais severos).
3. **Gatekeeper de Memória (`GateKeeperMemoria` — implementado):**
   - **Decisão de Resiliência (Caminho 2):** `PropostaMemoria` valida apenas `acaoMemoria != null` (fail-fast mínimo); todas as regras de negócio de memória vivem no `GateKeeperMemoria` para que erros da LLM no bloco de memória **não derrubem o cálculo do `Score` e do `Veredito`**.
   - Bloqueia schema mínimo incompleto (`categoria`, `titulo` ou `conteudo` vazios) em ações de escrita.
   - Bloqueia `SUBSTITUIR` sem `referencia` (`source_ref` anterior) válida.
   - Bloqueia sobrescrita automática cega de registro `vivenciado` (`statusVivenciados == true`), exigindo confirmação explícita.
   - `DecisaoMemoria` expõe *Static Factory Methods* (`autorizar` / `bloquear`) e garante no construtor compacto que todo bloqueio possui motivo não-vazio.

## 5. Desempenho e Segurança
- `stdout` exclusivo para JSON UTF-8; logs SLF4J travados em `System.err` (`simplelogger.properties`).
- Validação de payload na borda CLI (JSON inválido → exit code não-zero + erro limpo em `stderr`).
- Auditoria `@audit-fast` obrigatória antes de marcar como `Concluído`.

## 6. Validação
- [x] Stack instalada em `pom.xml` + Maven Wrapper (`.\mvnw.cmd`)
- [x] Fase 1: Enums + DTOs de entrada + `DtosContratoTest` (13/13 verdes)
- [x] Fase 2 (2.1 e 2.2): `VereditoOutput` + `DecisaoMemoria` (factories) + `GateKeeperMemoria` + `GateKeeperMemoriaTest` (24/24 verdes no total)
- [ ] Fase 2 (2.3): `CartorioTribunal` + `CartorioTribunalTest` (fronteiras `4.99`/`5.00`/`7.49`/`7.50`, veto RAG vs. Context7, `ADIAR_POC`)
- [ ] Fase 3: CLI Picocli + Jackson + Uber-JAR (`target/tribunal-cli.jar`) + testes de contrato CLI
- [ ] Revisão `@audit-fast` concluída

## 7. Procedimento de Rollback
Reverter arquivos criados em `src/main/java/br/tribunal/` e `src/test/java/br/tribunal/` mantendo `pom.xml` e governança `.agent/` intactos.
