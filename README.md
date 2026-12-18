# ⚖️ Tribunal Técnico — Skill Antigravity + Cartório Determinístico (Java 25)

Sistema híbrido de avaliação técnica pré-código que combina **debate adversarial estruturado em LLM** (**Acusador Red Team**, **Defensor** e **Juiz**) com um **Cartório Determinístico em Java 25 Puro** (`target/tribunal-cli.jar`), integrado ao `rag-technical-memory` (experiências vivenciadas) e ao `context7` (documentação oficial atualizada).

Projetado para ambientes com restrição rígida de cota de requisições (**1 req** no Modo Padrão ou **2 req** com Juiz Isolado), eliminando alucinações numéricas, vieses de ancoragem e sobrescritas acidentais na memória técnica.

---

## 🎯 O que é o Projeto e Para que Serve

Desenvolvi este projeto para resolver um problema recorrente no desenvolvimento assistido por IA: **modelos de linguagem tendem a concordar rápido demais com a primeira ideia apresentada**, podem errar cálculos ou pesos ao pontuar alternativas e raramente confrontam uma proposta nova com erros já vivenciados em projetos anteriores.

O **Tribunal Técnico** é uma **skill de governança pré-código para o Antigravity**, apoiada por um **Cartório Determinístico em Java 25 Puro**. Antes de escrever código ou assumir uma decisão cara de reverter, a skill submete a proposta a um julgamento estruturado:

1. **Pesquisa simétrica antes do debate:** consulta primeiro a memória técnica pessoal (`rag-technical-memory`) e depois a documentação oficial atualizada (`context7`), garantindo que Defesa e Acusação trabalhem sobre as mesmas evidências.
2. **Contraditório real (Red Team primeiro):** um **Acusador Red Team** ataca a proposta buscando falhas estruturais e *kill-shots* antes que o **Defensor** apresente seus argumentos — quebrando o viés de confirmação.
3. **Veredito 100% determinístico em Java:** o **Juiz** atribui apenas notas e flags objetivas em JSON; quem calcula o `Score` com `BigDecimal`, aplica vetos e valida a governança de memória é o CLI `tribunal-cli.jar` — eliminando alucinações matemáticas e bloqueando sobrescritas indevidas de aprendizados reais.

### 📌 Em quais casos usar?

- **Antes de iniciar um projeto (*Greenfield*):** validar stack, arquitetura, divisão de camadas e escolha de banco de dados ou mensageria.
- **Decisões de alto impacto ou difícil reversão:** modelagem de schema de banco, refatorações grandes, autenticação/autorização, segurança e infraestrutura.
- **Escolha entre abordagens ou bibliotecas:** comparar trade-offs reais (*ex.: solução enxuta vs. framework robusto, lib A vs. lib B*) com base em documentação atualizada e histórico próprio.
- **Validação de features médias e PoCs:** confirmar se a solução é proporcional ao escopo (evitando *overengineering*) usando os perfis `PADRAO` ou `MVP`.
- **Prevenção de regressões históricas:** detectar automaticamente se a ideia proposta conflita com uma **Anti-Decisão** ou trava de ambiente já registrada no seu RAG.

> **Quando NÃO usar (Bypass automático):** bugfixes triviais, ajustes cosméticos de UI/CSS, dúvidas rápidas de sintaxe ou renomeações simples. Nesses casos, a skill identifica o baixo risco e não consome requisições extras.

### 🌍 Em quais contextos se aplica?

- **Projetos pessoais, acadêmicos ou profissionais no Antigravity**, tanto *Greenfield* quanto *Brownfield*, independentemente da stack alvo (Java, TypeScript, Python, Godot, bancos de dados, infra, etc.).
- **Rotinas com cota restrita de requisições de IA**, onde é essencial obter rigor técnico em **1 ou 2 requisições** sem disparar múltiplos agentes desnecessariamente.
- **Fluxos que combinam memória de longo prazo (`rag-technical-memory`) + documentação viva (`context7`)**, exigindo confirmação humana explícita antes de persistir ou substituir qualquer aprendizado.
- **Referência prática de engenharia em Java 25 Puro**, demonstrando arquitetura limpa sem frameworks pesados (*Rich Domain*, `record`, `BigDecimal`, padrão *Strategy* em perfis, exceções semânticas, inversão de dependência e testes determinísticos).

### 💡 Exemplos de uso no dia a dia

- *"Antes de codar, passe pelo tribunal técnico a ideia de migrar o cache local para Redis nesse serviço."*
- *"Julgue no tribunal técnico se vale criar um microserviço separado ou manter um módulo no monólito."*
- *"Use o tribunal técnico para avaliar esse novo schema de banco antes de gerar a migration."*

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

## 🚦 Modos de Operação do Tribunal

A Skill classifica automaticamente a demanda entre **Bypass**, **Modo 1 req** e **Modo 2 req** (exibindo no topo da resposta o cabeçalho de transparência com modo, perfil, motivo e método executado). O **Modo 3** é estritamente *opt-in* sob pedido explícito.

| Modo | Quando Acionar | Custo | Perfil CLI | Como Funciona |
|:---|:---|:---|:---|:---|
| **Bypass** | Bugfixes triviais, UI/CSS, dúvidas sintáticas | 0 req | — | Não aciona o Tribunal |
| **Modo 1 req (Padrão)** | Features médias, libs menores, decisões reversíveis | **1 req** | `PADRAO` *(ou `MVP`)* | Busca Única (RAG + Context7) → Acusador Red Team (`3–5` ataques + *Kill-Shot*) → Defensor (`3–5` bullets) → Juiz inline → `tribunal-cli.jar`. *(Escala automaticamente para Modo 2 se o RAG revelar trava física ativa ou Anti-Decisão.)* |
| **Modo 2 req (Juiz Isolado)** | Início de projeto, schema de banco, refatoração grande, infra/segurança/auth | **2 req** | `RIGOROSO` | Busca Única → Acusação (`3–10`) → Defesa (`3–10`) → Réplica Cirúrgica opcional (`1–3`) → grava `dossie_atual.md` limpo → **1 subagente Juiz Isolado (`flash`)** → `tribunal-cli.jar` |
| **Modo 3 (3 Subagentes Isolados — *Opt-in*)** | Apenas sob **pedido explícito do usuário** para decisões irreversíveis de altíssimo risco | **~4 req** | `RIGOROSO` | Passa pelo `orchestration-judge` → Busca Única → **Defensor** e **Acusador** em 2 subagentes `research` paralelos → **Juiz** em subagente `self` isolado → `tribunal-cli.jar` |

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

### Comandos (Linux / macOS — Bash/Zsh)
```bash
# Dar permissão de execução ao Maven Wrapper (primeira vez)
chmod +x ./mvnw

# Compilar e rodar toda a suíte JUnit 5 (47 testes)
./mvnw test -q

# Gerar o Uber-JAR executável (target/tribunal-cli.jar)
./mvnw package -DskipTests -q

# Ver opções do CLI
java -jar target/tribunal-cli.jar --help
```

### Exemplo de Execução do Cartório CLI
```powershell
# Windows (PowerShell) — via arquivo JSON (recomendado para preservar UTF-8)
java -jar target/tribunal-cli.jar --input entrada.json --perfil PADRAO --pretty

# Windows (PowerShell) — via stdin com perfil RIGOROSO
Get-Content entrada.json -Raw | java -jar target/tribunal-cli.jar --perfil RIGOROSO --pretty
```
```bash
# Linux / macOS — via arquivo JSON ou stdin
java -jar target/tribunal-cli.jar --input entrada.json --perfil PADRAO --pretty
cat entrada.json | java -jar target/tribunal-cli.jar --perfil RIGOROSO --pretty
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

### Windows (PowerShell)
```powershell
$DEST = "$env:USERPROFILE\.gemini\config\skills\tribunal-tecnico"
New-Item -ItemType Directory -Force -Path $DEST | Out-Null
Copy-Item -Path ".\skills\tribunal-tecnico\*" -Destination $DEST -Recurse -Force
```

### Linux / macOS (Bash/Zsh)
```bash
DEST="$HOME/.gemini/config/skills/tribunal-tecnico"
mkdir -p "$DEST"
cp -R ./skills/tribunal-tecnico/* "$DEST/"

# Aponte a variável TRIBUNAL_JAR para o caminho do Uber-JAR (adicione ao ~/.bashrc ou ~/.zshrc)
export TRIBUNAL_JAR="$(pwd)/target/tribunal-cli.jar"
```

Para o passo a passo completo de validação e atualização entre máquinas, consulte **[`docs/instalacao-global-skill.md`](docs/instalacao-global-skill.md)**.
