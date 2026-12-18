---
name: code-guidelines
description: Diretrizes de código Java 25 Puro para o Cartório Determinístico (CartorioTribunal), incorporando java-backend-dev e lições do RAG.
scope: project-specific
always_on: true
---

# Diretrizes de Código — Java 25 Puro (`CartorioTribunal`)

## 1. DNA Java 25 (Alinhado a `java-backend-dev` e `RAG/ADR-001`)
1. **Java 25 Puro (Sem Spring Boot):** Projeto CLI leve, de inicialização rápida e zero daemon em background.
2. **Domínio Rico (*Rich Domain*):**
   - A lógica determinística de julgamento (fórmula ponderada, tabela de corte, regra de veto RAG vs. Context7, validação do Gatekeeper de Memória) vive em classes/records de domínio, não espalhada no `Main` ou em utilitários anêmicos.
3. **Imutabilidade com `record` e `enum`:**
   - Usar `public record` para contratos de entrada (`JulgamentoInput`, `NotasCriterios`, `FlagsEvidencia`, `PropostaMemoria`), saída (`VereditoOutput`, `DecisaoMemoria`) e Value Objects.
   - Usar `enum` fechado para `Veredito` (`APROVADO`, `APROVADO_COM_CONDICOES`, `REPROVADO`, `ADIAR_POC`) e `AcaoMemoria` (`MANTER`, `SUBSTITUIR`, `REGISTRAR_NOVO`).
4. **Precisão Numérica com `BigDecimal`:**
   - **Proibido usar `double` ou `float`** para notas, pesos (`0.30`, `0.30`, `0.20`, `0.20`), `Score` final e limiares de corte (`7.5`, `5.0`).
   - Usar `BigDecimal` criado via `String` (ex.: `new BigDecimal("0.30")`) com `RoundingMode.HALF_UP` e escala explícita (ex.: 2 casas decimais) para determinismo absoluto nas bordas (`5.00`, `7.50`).
5. **Exceções Semânticas:**
   - Criar exceções nomeadas para falhas de contrato/domínio (ex.: `PayloadInvalidoException`, `NotaForaDeFaixaException`, `ViolacaoGatekeeperMemoriaException`) sem lançar `RuntimeException` genérica.
6. **Isolamento Estrito de `stdout` vs. `stderr` (Lição `RAG/ADR-001`):**
   - `stdout` é reservado **exclusivamente** para o JSON estruturado de saída do veredito (encoding UTF-8 explícito).
   - Logs (SLF4J/Logback ou mensagens diagnósticas) devem ser direcionados exclusivamente para `stderr`.
7. **Separação LLM vs. Pós-Validador Determinístico (Lição `Projeto-seminario/ADR-002`):**
   - A LLM fornece apenas insumos estruturados (notas `0–10`, flags booleanas e intenção de memória).
   - O `CartorioTribunal` recalcula o `Score` do zero e impõe unilateralmente os vetos físicos/de ambiente (`travaAmbienteAtiva && !context7CorrigiuTrava` bloqueia `APROVADO`) e as travas do Gatekeeper de Memória.
8. **Compatibilidade Windows PowerShell (Lição `trabalhografo/troubleshooting/validacao-git-powershell-51`):**
   - Garantir leitura/escrita UTF-8 explícita (`StandardCharsets.UTF_8`) no CLI (suportando tanto `--input <arquivo>` quanto `stdin`) para evitar corrupção de acentos ou CRLF ao invocar o JAR pelo PowerShell no Windows.

## 2. Convenções de Pacotes e Arquitetura em Camadas
- Pacote oficial do projeto: `br.tribunal` (substituindo o boilerplate `org.example`), organizado por responsabilidade única (SRP):
  - `br.tribunal.domain`: tipos fundamentais do domínio (`Veredito`, `AcaoMemoria`, `PerfilTribunal` — Strategy de perfis `PADRAO`, `RIGOROSO`, `MVP`).
  - `br.tribunal.domain.exception`: hierarquia de exceções semânticas (`TribunalException`, `NotaForaDeFaixaException`, `ContratoInvalidoException`, `PayloadInvalidoException`).
  - `br.tribunal.domain.dtos`: `record`s imutáveis de entrada, saída e política (`NotasCriterios`, `FlagsEvidencias`, `PropostaMemoria`, `JulgamentoInput`, `VereditoOutput`, `DecisaoMemoria`, `ResultadoVeredito`, `PoliticaJulgamento`). Usar *Static Factory Methods* (ex.: `DecisaoMemoria.autorizar` / `bloquear`, `ResultadoVeredito.semVeto` / `comVeto`) e comparações tipadas por `enum` (`isAcao(AcaoMemoria)`) em vez de `String`.
  - `br.tribunal.service`: Domain Services puros sem I/O (`GateKeeperMemoria`, `CartorioTribunal` com `padrao()` e `comPerfil(PerfilTribunal)`), combinados via injeção de dependência por construtor (DIP) para testabilidade máxima. Regras degradáveis de negócio (como bloqueio de memória) vivem nos services, evitando derrubar o veredito no parsing do DTO.
  - `br.tribunal.cli`: adaptadores de borda (`JsonContratoAdapter` isolando Jackson + leitura UTF-8 com limite de 256 KB; `TribunalCli` com Picocli `--input`/`stdin`, `--pretty`, `--perfil`, JSON UTF-8 em `stdout`, logs SLF4J em `stderr`).
- A cada fase, validar criticamente aderência a boas práticas arquiteturais (SRP, DIP, imutabilidade, KISS/YAGNI e fronteiras claras entre domínio e I/O).
- Nomes de arquivos em `.agent/` sempre em `kebab-case`.

## 3. Regra de Interação (Aprendizagem Guiada)
- Nunca escrever nem dar spoiler do código final de produção em `src/main/java`.
- Orientar por etapas pequenas, explicar o "porquê" de cada decisão Java e revisar os arquivos após o usuário implementá-los.
- A geração automatizada de código pelo agente fica restrita a testes JUnit 5 (`src/test/java`), configuração de build (`pom.xml`) e documentação/governança (`.agent/`).
