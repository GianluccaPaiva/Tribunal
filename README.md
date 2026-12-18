# ⚖️ Tribunal Técnico — Skill Antigravity + Cartório Determinístico (Java 25)

Sistema híbrido de avaliação técnica pré-código que combina **debate adversarial estruturado em LLM** (**Acusador Red Team**, **Defensor** e **Juiz**) com um **Cartório Determinístico em Java 25 Puro** (`target/tribunal-cli.jar`), integrado ao `rag-technical-memory` (experiências vivenciadas) e ao `context7` (documentação oficial atualizada).

Projetado para ambientes com restrição rígida de cota de requisições (**1 req** no Modo Padrão ou **2 req** com Juiz Isolado), eliminando alucinações numéricas, vieses de ancoragem e sobrescritas acidentais na memória técnica.

---

## 🏛️ Arquitetura

```mermaid
flowchart LR
    U["Proposta Técnica"] --> P["Portão de Entrada\n(Bypass / Modo 1 / Modo 2)"]
    P --> B["Busca Única e Simétrica\nRAG -> Context7 -> Fundamentos"]
    B --> D["Debate Estruturado\n1º Acusador (Kill-Shot)\n2º Defensor\n3º Réplica (Modo 2)"]
    D --> J["Juiz (Inline ou Subagente Isolado)\nEmite JSON JulgamentoInput"]
    J --> CLI["Cartório Determinístico Java 25\ntarget/tribunal-cli.jar"]
    CLI --> V["VereditoOutput (stdout JSON)\nScore BigDecimal + Veto + Gatekeeper"]
    V --> H["Confirmação Humana\nantes de gravar no RAG"]
```

### Camadas Java 25 (`src/main/java/br/tribunal/`)
| Pacote | Responsabilidade | Componentes |
|:---|:---|:---|
| `br.tribunal.domain` | Tipos fechados e Strategy de perfis | `Veredito`, `AcaoMemoria`, `PerfilTribunal` (`PADRAO`, `RIGOROSO`, `MVP`) |
| `br.tribunal.domain.exception` | Hierarquia de exceções semânticas | `TribunalException`, `NotaForaDeFaixaException`, `ContratoInvalidoException`, `PayloadInvalidoException` |
| `br.tribunal.domain.dtos` | Value Objects imutáveis (`record`) + *Static Factories* | `NotasCriterios`, `FlagsEvidencias`, `PropostaMemoria`, `JulgamentoInput`, `DecisaoMemoria`, `ResultadoVeredito`, `VereditoOutput`, `PoliticaJulgamento` |
| `br.tribunal.service` | Domain Services puros sem I/O (DIP) | `GateKeeperMemoria`, `CartorioTribunal` |
| `br.tribunal.cli` | Adaptador de borda Picocli + Jackson | `JsonContratoAdapter` (trava `256 KB` UTF-8), `TribunalCli` |

### Entregável de Skill (`skills/tribunal-tecnico/`)
- [`skills/tribunal-tecnico/SKILL.md`](skills/tribunal-tecnico/SKILL.md) — protocolo operacional completo (Portão de Entrada, Rubrica `0–10`, Matriz de Flags, Contrato JSON, `# Resumo`).
- [`skills/tribunal-tecnico/references/prompts-agentes.md`](skills/tribunal-tecnico/references/prompts-agentes.md) — prompts pré-instruídos de Defensor, Acusador Red Team e Juiz Isolado.
- [`skills/tribunal-tecnico/references/arquitetura-tools-e-agentes.md`](skills/tribunal-tecnico/references/arquitetura-tools-e-agentes.md) — inventário de tools, algoritmo determinístico e política de agentes.

---

## 🛠️ Stack Tecnológica
- **Java 25 LTS** + **Maven Wrapper (`mvnw` / `mvnw.cmd`)**
- **Jackson (`jackson-databind 2.23.1`)** — JSON com suporte nativo a `record` e `BigDecimal`
- **Picocli (`4.7.7` + `picocli-codegen`)** — interface CLI (`--input`, `--pretty`, `--perfil`, `--help`, `--version`)
- **SLF4J Simple (`2.0.20`)** — logs travados em `System.err` (`stdout` 100% reservado para JSON UTF-8)
- **JUnit 5 (`5.14.5`)** — 47 testes unitários e de contrato CLI 100% determinísticos (sem Mockito)
- **Maven Shade Plugin (`3.6.0`)** — empacotamento do Uber-JAR executável `target/tribunal-cli.jar`

---

## 🚀 Como Compilar, Testar e Executar

### Pré-requisitos
- **JDK 25+** instalado e no `PATH` (`java -version`).

### Comandos (Windows PowerShell)
```powershell
# Compilar
.\mvnw.cmd compile -q

# Rodar toda a suíte JUnit 5 (47 testes)
.\mvnw.cmd test -q

# Gerar o Uber-JAR executável (target/tribunal-cli.jar)
.\mvnw.cmd package -DskipTests -q

# Ver opções do CLI
java -jar target/tribunal-cli.jar --help
```

### Exemplo de Execução do Cartório CLI
```powershell
# Via arquivo JSON (recomendado no Windows para preservar UTF-8)
java -jar target/tribunal-cli.jar --input entrada.json --perfil PADRAO --pretty

# Via stdin com perfil RIGOROSO
Get-Content entrada.json -Raw | java -jar target/tribunal-cli.jar --perfil RIGOROSO --pretty
```

#### Perfis Determinísticos (`--perfil`)
| Perfil | Pesos (`Escopo / Risco / Custo / Maturidade`) | `APROVADO` | `APROVADO_COM_CONDICOES` |
|:---|:---|:---|:---|
| `PADRAO` *(default)* | `0.30 / 0.30 / 0.20 / 0.20` | `>= 7.50` | `>= 5.00` |
| `RIGOROSO` | `0.25 / 0.40 / 0.15 / 0.20` | `>= 8.00` | `>= 6.00` |
| `MVP` | `0.35 / 0.20 / 0.30 / 0.15` | `>= 7.00` | `>= 4.50` |

- **Regra de Veto RAG vs. Context7:** se `ambienteAtivo == true` e `documentacaoAtiva == false`, o Cartório **proíbe `APROVADO`** (rebaixando para `APROVADO_COM_CONDICOES` com `vetoAplicado: true`).
- **Piso de Evidência:** se `evidenciaForte == false`, retorna `ADIAR_POC` independente da nota.
- **Gatekeeper de Memória:** bloqueia `SUBSTITUIR` sem `referencia` válida ou sobre registro `vivenciado` (`statusVivenciados: true`) **sem derrubar o veredito técnico**.

---

## 🌐 Instalação Global da Skill no Antigravity
Consulte o passo a passo completo (Windows, Linux/macOS, variável `TRIBUNAL_JAR` e verificação) em **[`docs/instalacao-global-skill.md`](docs/instalacao-global-skill.md)**.
