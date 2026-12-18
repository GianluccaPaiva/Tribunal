# ADR-002: Exceções Semânticas, Static Factories, Strategy (`PerfilTribunal`) e Adapter (`JsonContratoAdapter`)

- **Data:** 2026-12-17
- **Status:** `Implementado` *(validado com 47/47 testes JUnit 5 verdes e Uber-JAR `target/tribunal-cli.jar`)*

---

## 1. Contexto e Motivação
Após a aprovação da [ADR-001](ADR-001-arquitetura-tribunal-tecnico.md) e a implementação inicial dos DTOs e serviços do `CartorioTribunal`, surgiram 4 necessidades concretas de design para manter o código idiomático em Java 25, resiliente a erros da LLM e preparado para múltiplos perfis de rigor:
1. Substituir `IllegalArgumentException` genérica por exceções semânticas que separem erros de nota, contrato e payload de I/O.
2. Evitar que falhas da LLM apenas no bloco de memória derrubem o cálculo do `Score` e do `Veredito` (economia de cota).
3. Permitir selecionar o rigor do julgamento no CLI (`PADRAO`, `RIGOROSO`, `MVP`) sem duplicar `CartorioTribunal` nem espalhar `if/else`.
4. Isolar o acoplamento de I/O, limite de payload (`256 KB`) e Jackson (`ObjectMapper`) fora da classe Picocli (`TribunalCli`).

## 2. Decisão Arquitetural
Consolidar a arquitetura em **5 subpacotes** sob `br.tribunal`:
1. **Hierarquia de Exceções Semânticas (`br.tribunal.domain.exception`):**
   - `TribunalException` (abstrata base, preserva mensagem e `Throwable causa`)
   - `NotaForaDeFaixaException` (notas fora de `[0, 10]` ou nulas em `NotasCriterios`)
   - `ContratoInvalidoException` (invariantes de DTOs, serviços e dependências nulas)
   - `PayloadInvalidoException` (JSON vazio/malformado, falha de leitura ou payload > `256 KB`)
2. **Resiliência de Memória (Caminho 2):**
   - `PropostaMemoria` valida apenas `acaoMemoria != null` e expõe `isAcao(AcaoMemoria)` tipado por `enum`.
   - `GateKeeperMemoria` concentra todas as regras degradáveis (`MANTER`, schema mínimo, `SUBSTITUIR` sem `referencia`, proteção de registro `vivenciado`) e retorna `DecisaoMemoria.bloquear(motivo)` sem derrubar o veredito técnico.
3. **Static Factory Methods (Domínio Rico):**
   - `DecisaoMemoria.autorizar(acao)` / `bloquear(motivo)` (invariante garante motivo obrigatório em bloqueios)
   - `ResultadoVeredito.semVeto(veredito)` / `comVeto(veredito)`
   - `VereditoOutput.factoryVereditoOutput(...)`
   - `CartorioTribunal.padrao()` / `comPerfil(PerfilTribunal)`
   - `TribunalCli.padrao()` / `comStreams(InputStream, PrintStream)` (permite testes CLI em memória sem tocar `System.in`/`System.out` globais)
4. **Strategy / Policy Object (`PoliticaJulgamento` + `PerfilTribunal`):**
   - `PoliticaJulgamento` (`record`) valida soma dos 4 pesos == `1.00` e `0 <= corteCondicoes < corteAprovado <= 10`.
   - `PerfilTribunal` define `PADRAO` (`0.30/0.30/0.20/0.20`, cortes `7.50/5.00`), `RIGOROSO` (`0.25/0.40/0.15/0.20`, cortes `8.00/6.00`) e `MVP` (`0.35/0.20/0.30/0.15`, cortes `7.00/4.50`), selecionáveis via `--perfil` no Picocli.
5. **Adapter (`JsonContratoAdapter`):**
   - Isola `ObjectMapper`, leitura UTF-8 de arquivo/`stdin` e trava defensiva de `256 KB` fora do `TribunalCli`.

## 3. Alternativas Consideradas e Descartadas (Anti-Decisões)
- **Classe `*Utils` para operações matemáticas de `BigDecimal`:** Descartada por ser anti-padrão anêmico e indireção sem valor sobre `.multiply()`/`.add()` nativos da JDK.
- **Validar `referencia`/`conteudo` no construtor de `PropostaMemoria`:** Descartada porque um erro da LLM só na memória abortaria o CLI antes de entregar o `Score` e o `Veredito`.
- **Comparação de `AcaoMemoria` por `String` (`Arrays.stream`):** Descartada por perda de type-safety e bug de comparação contra o enum em vez da instância.
- **Builder, Chain of Responsibility, Singleton, Observer, Decorator e Abstract Factory:** Descartados por *overengineering* (YAGNI) para o porte e natureza síncrona do CLI.

## 4. Mapeamento de Arquivos
| Pacote | Arquivos |
|:---|:---|
| `br.tribunal.domain` | `Veredito`, `AcaoMemoria`, `PerfilTribunal` |
| `br.tribunal.domain.exception` | `TribunalException`, `NotaForaDeFaixaException`, `ContratoInvalidoException`, `PayloadInvalidoException` |
| `br.tribunal.domain.dtos` | `NotasCriterios`, `FlagsEvidencias`, `PropostaMemoria`, `JulgamentoInput`, `DecisaoMemoria`, `ResultadoVeredito`, `VereditoOutput`, `PoliticaJulgamento` |
| `br.tribunal.service` | `GateKeeperMemoria`, `CartorioTribunal` |
| `br.tribunal.cli` | `JsonContratoAdapter`, `TribunalCli` |

## 5. Análise de Risco e Mitigação
| Risco | Impacto | Mitigação |
|:---|:---|:---|
| Perfil com soma de pesos != `1.00` | Score distorcido | Invariante no construtor compacto de `PoliticaJulgamento` |
| Payload gigante em `stdin` ou arquivo | OOM local | Trava de `256 KB` (`MAX_PAYLOAD_BYTES`) em `JsonContratoAdapter` |
| Logs contaminando `stdout` JSON | Quebra de parsing pela Skill | `TribunalCli` captura `TribunalException`, loga via SLF4J (`stderr`) e retorna exit code `1` com `stdout` vazio |

## 6. Consequências (Trade-offs Aceitos)
- **Mais fácil:** testar `CartorioTribunal` e `TribunalCli` em memória (47/47 testes JUnit 5), trocar rigor via `--perfil` e adicionar novos formatos/subcomandos no futuro.
- **Mais difícil:** manter coerência entre os nomes de campos dos `record`s Java e o contrato JSON emitido pela Skill (mitigado pelos testes de contrato em `TribunalCliTest`).

## 7. Comandos de Rollback
Reverter os commits correspondentes aos arquivos listados na seção 4 e reexecutar `.\mvnw.cmd test -q`.
