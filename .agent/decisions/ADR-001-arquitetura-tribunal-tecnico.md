# ADR-001: Arquitetura do Sistema de Tribunal Técnico (Skill + Cartório Determinístico em Java 25)

- **Data:** 2026-12-17
- **Status:** `Aprovado` *(stack instalada em `pom.xml` e validada com Maven Wrapper `./mvnw.cmd`)*

---

## 1. Contexto e Motivação
Avaliar ideias, métodos de solução e inicializações de projetos antes de escrever código exige debate adversarial (**Defensor**, **Acusador / Red Team** e **Juiz**), mas o ambiente Antigravity possui restrição rígida de cota/custo de requisições. Um fluxo multiagente puro (6–10 requisições por análise) é inviável. Além disso, delegar cálculos de score, regras de veto e validação de schema de memória exclusivamente à LLM abre margem para alucinações numéricas e sobrescrita indevida de aprendizados no `rag-technical-memory`.

## 2. Decisão Arquitetural
Adotar uma arquitetura híbrida em duas camadas desacopladas:

### 2.1. Camada Qualitativa (Skill Antigravity — 1 ou 2 requisições)
- **Portão de Entrada:**
  - *Bypass:* bugfixes triviais, ajustes de UI/CSS, dúvidas sintáticas.
  - *Modo 1 req (padrão):* features, libs menores, decisões reversíveis (tudo em memória).
  - *Modo 2 req (Juiz isolado):* início de projeto, schema de banco, refatoração grande, mudança de infra — usando um único arquivo temporário sobrescrevível `.agent/tmp/dossie_atual.md` (gitignored).
- **Pré-julgamento Único e Simétrico (Evidências em Cascata):**
  1. `rag-technical-memory` (`buscar_memoria_tecnica` com `incluir_substituidos: true` para capturar travas de ambiente/versão).
  2. `context7` (fallback em *cold start* ou verificação de versão/correção em bibliotecas atualizáveis).
  3. Fundamentos de Engenharia (piso mínimo quando RAG e Context7 não retornam evidência forte).
- **Debate Enxuto:** Defensor (3–5 bullets com precedentes) e Acusador (3–5 ataques concretos, sem desperdiçar munição em erros já resolvidos).

### 2.2. Camada Determinística (CLI `CartorioTribunal` em Java 25 Puro)
A LLM emite apenas insumos estruturados em JSON (notas `0–10`, flags booleanas e intenção de memória). O CLI Java executa deterministicamente:
- **Fórmula Ponderada (`BigDecimal`, escala 2, `HALF_UP`):**
  $$\text{Score} = (\text{Escopo} \times 0.30) + (\text{Risco} \times 0.30) + (\text{Custo} \times 0.20) + (\text{Maturidade} \times 0.20)$$
- **Tabela de Corte:**
  - Sem RAG nem doc forte (evidência insuficiente) → `ADIAR_POC` (`ADIAR / FAZER PoC`).
  - `Score >= 7.50` → `APROVADO`.
  - `5.00 <= Score < 7.50` → `APROVADO_COM_CONDICOES`.
  - `Score < 5.00` → `REPROVADO`.
- **Regra de Desempate / Veto RAG vs. Context7:**
  - Se `travaAmbienteAtiva == true` e `context7CorrigiuTrava == false`, **proíbe `APROVADO`** (rebaixa para `APROVADO_COM_CONDICOES` se `Score >= 5.00`, ou mantém `REPROVADO` se `< 5.00`).
- **Gatekeeper de Memória (`MANTER`, `SUBSTITUIR`, `REGISTRAR_NOVO`):**
  - Valida schema mínimo do bloco de memória.
  - Bloqueia `[SUBSTITUIR]` sem `idRegistroAnterior` válido e bloqueia sobrescrita cega de registro `vivenciado`.
  - A gravação efetiva no `rag-technical-memory` ocorre **somente após confirmação explícita do usuário**.

### 2.3. Experiências do RAG Incorporadas desde o Dia 0
| Registro no RAG | Lição Aplicada neste Projeto |
|:---|:---|
| `RAG/ADR-001` | Java 25 Puro sem Spring Boot (startup rápido, zero daemon) + **isolamento estrito de `stdout`** (apenas JSON UTF-8) com logs exclusivamente em `stderr`. |
| `RAG/troubleshooting/mockito-java25-attach-pipe-windows` | Evitar Mockito nos testes de domínio puro (JUnit 5 puro) para eliminar travamento do ByteBuddy self-attach no Maven Surefire em Windows Sandbox. |
| `Projeto-seminario/ADR-002` | Separar autonomia qualitativa da LLM de um pós-validador determinístico rígido que impõe vetos físicos/regras de negócio contra alucinação. |
| `trabalhografo/troubleshooting/validacao-git-powershell-51` | Forçar UTF-8 explícito (`StandardCharsets.UTF_8`) em `stdin`/`stdout` e suportar `--input <arquivo>` para evitar problemas de encoding/CRLF no PowerShell Windows. |

### 2.4. Stack Aprovada e Instalada (`pom.xml`)
- **Java 25 LTS** (`<maven.compiler.release>25</maven.compiler.release>`) com `groupId` `br.com.tribunal`.
- **JSON:** `com.fasterxml.jackson.core:jackson-databind:2.23.1` (suporte nativo a Java `record` e `BigDecimal`).
- **CLI:** `info.picocli:picocli:4.7.7` + `info.picocli:picocli-codegen:4.7.7` (annotation processor para subcomandos, flags, ajuda e exit codes).
- **Logging:** `org.slf4j:slf4j-api:2.0.20` + `org.slf4j:slf4j-simple:2.0.20` com `src/main/resources/simplelogger.properties` forçando `System.err` (`stdout` 100% livre para JSON).
- **Testes:** `org.junit.jupiter:junit-jupiter:5.14.5` (JUnit 5 puro, sem Mockito).
- **Empacotamento e Build:** `maven-shade-plugin:3.6.0` (gera Uber-JAR `target/tribunal-cli.jar`) + **Maven Wrapper (`mvnw` / `mvnw.cmd`)**.
- **Versionamento:** `.agent/` e `AGENTS.md` serão versionados no Git/GitHub (mantendo apenas `.agent/tmp/` e `relatorios/` no `.gitignore`).

## 3. Alternativas Consideradas e Descartadas (Anti-Decisões)
- **Orquestração multiagente pura (6–10 requisições por avaliação):** Descartada por inviabilidade de cota/custo no Antigravity.
- **Spring Boot / Quarkus para o Cartório:** Descartado por overengineering, overhead de startup e memória em uma CLI síncrona sem HTTP nem banco de dados.
- **Uso de `double`/`float` para fórmula ponderada:** Descartado por imprecisão binária nas fronteiras `5.00` e `7.50`.
- **Deixar o cálculo de score e o veto apenas no prompt da LLM:** Descartado por risco de inconsistência aritmética e bypass silencioso de travas do RAG.
- **Testes de domínio acoplados a Mockito no Java 25 / Windows:** Descartado pelo histórico de travamento no attach pipe do Surefire e por ser desnecessário em domínio determinístico puro.

## 4. Mapeamento de Arquivos (Planejado)
| Arquivo / Módulo | Papel na Decisão |
|:---|:---|
| `pom.xml` | Dependências enxutas (Java 25, Jackson, JUnit 5, Shade Plugin) |
| `src/main/java/<pacote>/domain/` | Records de contrato, `CartorioTribunal`, fórmula `BigDecimal`, regras de veto e `GatekeeperMemoria` |
| `src/main/java/<pacote>/cli/` | Entrypoint CLI (`stdin`/`--input`, JSON UTF-8 em `stdout`, erros em `stderr`, exit codes) |
| `src/test/java/<pacote>/` | Suíte JUnit 5 determinística (`@Nested`, `@ParameterizedTest`, testes de contrato CLI) |
| `.agent/skills/tribunal-tecnico/SKILL.md` *(ou local alinhado)* | Skill final do Antigravity conectando RAG + Context7 + Debate + Cartório CLI |

## 5. Antes vs. Depois
```diff
- Projeto Maven vazio (org.example.Main) sem governança nem contratos definidos
+ Governança .agent/ + Arquitetura híbrida (Skill 1-2 req + Cartório determinístico Java 25)
```

## 6. Análise de Risco e Mitigação
| Risco | Impacto | Mitigação |
|:---|:---|:---|
| JSON malformado ou notas fora de `0–10` gerados pela LLM | Veredito inválido | Validação estrita no CLI com exit code não-zero e erro estruturado em `stderr` |
| Ruído de logs corrompendo `stdout` JSON | Quebra de parsing pela Skill | Redirecionar todo log para `stderr` e validar em teste de contrato CLI |
| Encoding UTF-8 / acentuação quebrada no PowerShell | Corrupção de justificativas | Forçar `StandardCharsets.UTF_8` + oferecer flag `--input <arquivo>` |
| Sobrescrita acidental no RAG | Perda de histórico de trava vivenciada | Gatekeeper valida `idRegistroAnterior` + exigência de confirmação humana |

## 7. Consequências (Trade-offs Aceitos)
- **O que fica mais fácil:** Avaliações rápidas (1–2 req), vereditos 100% reproduzíveis, testes instantâneos sem mocks e zero custo de infra.
- **O que fica mais difícil / limitações:** Exige build prévio do JAR local (`mvn package`) antes da primeira invocação pela Skill; a qualidade dos argumentos qualitativos ainda depende do dossiê retornado pelo RAG/Context7.

## 8. Comandos de Rollback
```powershell
# Caso a ADR seja substituída ou revertida antes da implementação:
# Marcar Status como Revertido ou criar ADR-002 substituindo esta decisão.
```
