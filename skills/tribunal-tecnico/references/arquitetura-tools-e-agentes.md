# 🏗️ Arquitetura de Tools, Algoritmo Determinístico e Política de Agentes

> Documento complementar à Skill [`SKILL.md`](../SKILL.md) do **Sistema de Tribunal Técnico**. Detalha todas as tools envolvidas, o algoritmo determinístico executado em Java 25 e a análise arquitetural sobre **agentes isolados vs. execução enxuta**.

---

## 1. Inventário de Tools Utilizadas pela Skill

| Camada | Tool / Artefato | Papel no Fluxo | Quem Executa |
|:---|:---|:---|:---|
| **Memória Histórica (RAG)** | MCP `rag-technical-memory` (`buscar_memoria_tecnica`, `salvar_aprendizado`, `atualizar_status_aprendizado`) | Busca travas vivenciadas (incluindo `status: substituido`) no pré-julgamento e persiste aprendizados após confirmação humana | Agente (Skill) |
| **Lei Vigente (Docs)** | MCP `context7` (`resolve-library-id`, `query-docs`) | Fallback em *cold start* e validação de versões/correções oficiais de bibliotecas (`documentacaoAtiva`) | Agente (Skill) |
| **Motor Determinístico (CLI)** | `java -jar C:/Users/gianl/tribunal/target/tribunal-cli.jar` | Calcula `Score` em `BigDecimal`, aplica tabela de corte, impõe veto RAG vs. Context7 e executa o `GateKeeperMemoria` | Processo Java 25 local |
| **Ponte Temporária (Modo 2 req)** | `.agent/tmp/dossie_atual.md` e `.agent/tmp/julgamento_atual.json` | Isola o Juiz em sessão/contexto limpo e garante UTF-8 sem corrupção no PowerShell (ambos gitignored) | Sistema de arquivos local |

---

## 2. Algoritmo Determinístico do Cartório (`CartorioTribunal` — Java 25)

Toda decisão numérica e de segurança roda fora da LLM, em Java puro sem frameworks web e sem `double`/`float`:

### 2.1. Fórmula Ponderada e Perfis (`PerfilTribunal` — Strategy)
$$\text{Score} = \text{round}_{2,\text{HALF\_UP}}(E \cdot w_E + R \cdot w_R + C \cdot w_C + M \cdot w_M)$$

| Perfil (`--perfil`) | Pesos (`Escopo / Risco / Custo / Maturidade`) | Corte `APROVADO` | Corte `APROVADO_COM_CONDICOES` | Uso Recomendado |
|:---|:---|:---|:---|:---|
| **`PADRAO`** *(default)* | `0.30 / 0.30 / 0.20 / 0.20` | `>= 7.50` | `>= 5.00` | Modo 1 req (features, libs menores) |
| **`RIGOROSO`** | `0.25 / 0.40 / 0.15 / 0.20` | `>= 8.00` | `>= 6.00` | Modo 2 req (banco, infra, segurança, arquitetura base) |
| **`MVP`** | `0.35 / 0.20 / 0.30 / 0.15` | `>= 7.00` | `>= 4.50` | Protótipos rápidos e PoCs descartáveis |

### 2.2. Ordem Exata das Regras de Veredito e Veto
1. **Validação de entrada (`JsonContratoAdapter`):** rejeita payload vazio, JSON inválido ou tamanho `> 256 KB` (`exit code 1`, `stdout` vazio, erro em `stderr`).
2. **Faixa de notas (`NotasCriterios`):** cada nota deve estar em `[0, 10]` em `BigDecimal`.
3. **Piso de evidência:** se `evidenciaForte == false` → veredito imediato **`ADIAR_POC`** (`vetoAplicado = false`).
4. **Tabela de corte:** compara `scoreFinal` contra `corteAprovado` e `corteCondicoes` do perfil ativo (`APROVADO`, `APROVADO_COM_CONDICOES` ou `REPROVADO`).
5. **Veto RAG vs. Context7:** se `veredito == APROVADO && ambienteAtivo == true && documentacaoAtiva == false` → rebaixa unilateralmente para **`APROVADO_COM_CONDICOES`** e marca `vetoAplicado = true`. *(Nunca promove `REPROVADO` nem altera `ADIAR_POC`.)*

### 2.3. Gatekeeper de Memória (`GateKeeperMemoria`)
Roda de forma **degradável** (nunca derruba o cálculo do `Score` nem do `Veredito` se a LLM errar no bloco de memória):
1. `MANTER` → autorizado (`bloqueada = false`).
2. `REGISTRAR_NOVO` ou `SUBSTITUIR` com `categoria`, `titulo` ou `conteudo` vazio → bloqueado (`acaoMemoriaAutorizada = MANTER`, `bloqueada = true`).
3. `SUBSTITUIR` com `referencia` (`source_ref` anterior) vazia → bloqueado.
4. `SUBSTITUIR` com `statusVivenciados == true` → bloqueado contra sobrescrita automática cega, exigindo confirmação explícita do usuário.

---

## 3. Decisão sobre Agentes Isolados (Defensor, Acusador e Juiz)

Uma dúvida central do Tribunal é: **devemos spawnar 3 subagentes separados (Defensor, Acusador e Juiz) ou manter 1–2 requisições?**

### Comparativo Técnico

| Estratégia | Arquitetura de Agentes | Custo de Requisições | Isolamento de Viés | Decisão na Arquitetura (`ADR-001`) |
|:---|:---|:---|:---|:---|
| **Modo 1 (Padrão)** | 1 agente único assume sequencialmente os papéis **Defensor** → **Acusador** → **Juiz** + CLI Java | **1 req** | Médio (compensado pelo teto de 3–5 ataques obrigatórios + CLI determinístico) | **Padrão oficial** para features e decisões reversíveis |
| **Modo 2 (Juiz Isolado)** | Agente principal faz Busca + **Defensor** + **Acusador** e grava `.agent/tmp/dossie_atual.md`; **1 subagente isolado (`Juiz`)** lê apenas o dossiê limpo + CLI Java `--perfil RIGOROSO` | **2 req** | **Alto no julgamento** (o Juiz não vê o histórico emocional/conversa do usuário) | **Recomendado** para início de projeto, banco, infra e refatoração grande |
| **Modo 3 (3 Subagentes Isolados)** | 1 subagente **Defensor** + 1 subagente **Acusador** + 1 subagente **Juiz** + coordenador | **4 a 6+ req** | Máximo (zero contaminação entre papéis) | **Descartado como padrão (`Anti-Decisão`):** viola a restrição rígida de cota no Antigravity; só justificável sob pedido explícito do usuário em decisões irreversíveis de alto risco (passando antes pelo `orchestration-judge`) |

### Como os Agentes são Criados no Antigravity (Pré-Instruídos em `prompts-agentes.md`)
No Antigravity, uma Skill **não** instancia agentes automaticamente ao ser carregada — ela funciona como um protocolo executável que define **quando** rodar inline e **quando** invocar `invoke_subagent` com prompts pré-instruídos (documentados em [`prompts-agentes.md`](prompts-agentes.md)):
- **Modo 1 req (Inline):** 0 chamadas a `invoke_subagent`; o agente atual aplica sequencialmente os prompts pré-instruídos de Defensor, Acusador e Juiz na mesma requisição e chama `target/tribunal-cli.jar`.
- **Modo 2 req (Juiz Isolado):** o coordenador executa Busca + Defensor + Acusador, salva `.agent/tmp/dossie_atual.md` e chama `invoke_subagent(TypeName="self", Role="Juiz Tecnico Isolado")` injetando o prompt pré-instruído do Juiz (usa `self` para ter acesso ao terminal e rodar `target/tribunal-cli.jar`).
- **Modo 3 (Sob Demanda Extrema):** exige avaliação prévia do `orchestration-judge`; dispara `Defensor` e `Acusador` em paralelo (`TypeName="research"`, somente leitura) sobre `.agent/tmp/dossie_atual.md` e depois o `Juiz` (`TypeName="self"`).

### Resumo Prático da Política de Agentes
- **Defensor e Acusador NÃO precisam de subagentes separados** na rotina diária: ambos recebem exatamente o mesmo dossiê de evidências (RAG + Context7), têm formato rígido (3–5 bullets cada) e o Acusador é proibido de omitir ataques concretos.
- **O Juiz ganha isolamento real no Modo 2 req** (via `.agent/tmp/dossie_atual.md`), eliminando o viés de confirmação da conversa principal pagando apenas **+1 requisição**.
- **O Cartório Java (`target/tribunal-cli.jar`)** substitui a necessidade de "agentes verificadores extras" com **0 requisições de LLM** e **100% de determinismo**.

---

## 4. Promoção de Local → Global (Checklist de Validação)

Antes de copiar `skills/tribunal-tecnico/` para `~/.gemini/config/skills/tribunal-tecnico/`:
1. [x] Rodar **1 julgamento real em Modo 1 req** (`--perfil PADRAO`) testando a leitura do RAG, Context7 e execução real do `target/tribunal-cli.jar`.
2. [x] Rodar **1 julgamento real em Modo 2 req** (`--perfil RIGOROSO`) validando gravação/leitura de `.agent/tmp/dossie_atual.md` e isolamento do Juiz (`invoke_subagent`).
3. [x] Validar **1 cenário de bloqueio do Gatekeeper** (ex.: `SUBSTITUIR` de registro `vivenciado`), além de Veto RAG vs. Context7, `ADIAR_POC`, `--perfil MVP` e erro de JSON inválido confirmando `stdout` vazio e zero escrita no RAG sem confirmação humana.
4. [x] Promovida para `C:\Users\gianl\.gemini\config\skills\tribunal-tecnico/` e validada fora do workspace (`CWD=%TEMP%`, `EXIT_CODE=0`, JSON limpo).
