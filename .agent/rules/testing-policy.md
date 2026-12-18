---
name: testing-policy
description: Estratégia de testes automatizados baseada em risco (RBT) para Java 25 / Maven / JUnit 5, incorporando lições aprendidas do RAG no Windows.
scope: universal
always_on: true
---

# Política de Testes Automatizados (RBT — Java 25 / Maven)

## 1. Matriz de Testes por Risco (RBT)
| Nível | Camada / Tipo | Estratégia |
|:---|:---|:---|
| **Nível 1** | Documentação, templates, formatação cosmética | Sem testes automatizados. |
| **Nível 2** | Domínio puro (`CartorioTribunal`, fórmula ponderada, tabela de corte, regra de veto RAG vs. Context7, Gatekeeper de memória) | **Testes unitários 100% determinísticos com JUnit 5 puro** (`@Nested`, `@DisplayName`, padrão AAA), zero I/O, zero mocks. |
| **Nível 3** | Contrato CLI (`stdin`/`stdout`/`stderr`, códigos de saída, parsing/serialização JSON, limites de payload `256 KB`, `--perfil`) | Testes de integração em memória via `TribunalCli.comStreams(in, out)` (sem mutar `System.in`/`System.out` globais) e `@TempDir`, validando JSON exato e `stdout` vazio em erros. |

## 2. Guardrail Aprendido do RAG (`RAG/troubleshooting/mockito-java25-attach-pipe-windows`)
- **Priorizar JUnit 5 puro (sem Mockito):** Como o núcleo do `CartorioTribunal` é determinístico, evitar Mockito no domínio elimina o risco conhecido de travamento do ByteBuddy self-attach (`\\.\pipe\javatool-...`) no Maven Surefire em Java 25 no Windows Sandbox.
- **Se Mockito for estritamente necessário no futuro:** Configurar explicitamente `-javaagent` para `byte-buddy-agent` no `maven-surefire-plugin` e inspecionar `target/surefire-reports/*.dumpstream` caso qualquer fork congele.

## 3. Execução Cirúrgica
- Executar testes apenas da classe afetada durante o desenvolvimento:
  - Com wrapper (quando configurado): `./mvnw.cmd test -Dtest=<ClasseDeTeste> -q`
  - Via Maven local (fallback atual): `& "C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.6\plugins\maven\lib\maven3\bin\mvn.cmd" test -Dtest=<ClasseDeTeste> -q`
- Proibido usar `Thread.sleep(...)` em testes; todo teste deve ser determinístico e rápido.
