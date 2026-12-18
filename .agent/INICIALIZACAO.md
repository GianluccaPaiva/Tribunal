# ⚖️ Índice Mestre de Governança — Sistema de Tribunal Técnico (`.agent/INICIALIZACAO.md`)

| Campo | Valor |
|:---|:---|
| **Projeto** | `tribunal` — Sistema de Tribunal Técnico (Skill Antigravity + Cartório Determinístico Java) |
| **Stack Detectada** | Java 25 LTS (OpenJDK Temurin 25.0.5.1) + Maven (`pom.xml`) + Skill Antigravity + MCPs (`rag-technical-memory`, `context7`) |
| **Modo Operacional** | Greenfield (`ADR-001` aprovada; stack instalada em `pom.xml`) |
| **Branch Ativa** | Repositório Git ainda não inicializado (`.git` ausente) |
| **Plataforma Alvo** | CLI Local (Windows / Linux / macOS) invocada por Skill do Antigravity |
| **Validação Estática Oficial** | `.\mvnw.cmd compile -q` |

---

## ⚡ Roteiro Rápido (Economia de Tokens)
1. Leia este índice e **apenas** os documentos diretamente ligados à tarefa atual (nunca carregue templates ou todas as regras de uma vez sem necessidade).
2. Localize símbolos via `ast-grep` (código Java) ou `rg` (Markdown/config) antes de ler blocos específicos de arquivo.
3. Consulte `rag-technical-memory` (`buscar_memoria_tecnica`) antes de investigar bugs ou propor decisões arquiteturais.
4. Consulte `context7` antes de fixar versões ou APIs de bibliotecas novas no `pom.xml`.

---

## 🗂️ Mapa de Diretórios
| Pasta | Finalidade | Documentos Ativos |
|:---|:---|:---|
| [`.agent/rules/`](rules/) | Políticas universais e diretrizes Java 25 | `feature-lifecycle-policy.md`, `infrastructure-change-policy.md`, `testing-policy.md`, `reporting-policy.md`, `security-policy.md`, `code-guidelines.md` |
| [`.agent/features/`](features/) | Especificações de funcionalidades e contratos | `template-feature.md`, [`cartorio-tribunal-cli.md`](features/cartorio-tribunal-cli.md) |
| [`.agent/decisions/`](decisions/) | ADRs imutáveis e Anti-Decisões | `template-decisao-adr.md`, [`ADR-001`](decisions/ADR-001-arquitetura-tribunal-tecnico.md), [`ADR-002`](decisions/ADR-002-design-patterns-excecoes-semanticas-e-perfis.md) |
| [`.agent/troubleshooting/`](troubleshooting/) | Erros operacionais, build e ambiente | `template-troubleshooting.md`, [`erros-build-maven-sandbox-jackson.md`](troubleshooting/erros-build-maven-sandbox-jackson.md) |
| `.agent/tmp/` | Dossiê temporário sobrescrevível (Modo 2 req) | `dossie_atual.md` *(ignorado no `.gitignore`)* |

---

## 📋 Tabela de Features
| Feature | Status | Risco (RBT) | Spec |
|:---|:---|:---|:---|
| Inicialização da Governança `.agent/` + Stack (`ADR-001`) | `Concluído` | Nível 2 | [`ADR-001`](decisions/ADR-001-arquitetura-tribunal-tecnico.md) |
| CLI Determinístico `CartorioTribunal` (Fases 1–3 + `ADR-002` concluídas — 47/47 verdes + `--perfil` + Uber-JAR + `@audit-fast`) | `Concluído` | Nível 3 | [`cartorio-tribunal-cli.md`](features/cartorio-tribunal-cli.md) |
| Skill do Tribunal Técnico para Antigravity (produto em `skills/tribunal-tecnico/` + instalada e validada globalmente em `~/.gemini/config/skills/tribunal-tecnico/`) | `Concluído` | Nível 3 | [`SKILL.md`](../skills/tribunal-tecnico/SKILL.md) / [`arquitetura-tools-e-agentes.md`](../skills/tribunal-tecnico/references/arquitetura-tools-e-agentes.md) / [`instalacao-global-skill.md`](../docs/instalacao-global-skill.md) |

---

## 🛠️ Comandos Operacionais Essenciais
```powershell
# Compilação rápida (validação estática)
.\mvnw.cmd compile -q

# Teste cirúrgico de uma classe específica (JUnit 5)
.\mvnw.cmd test -Dtest=CartorioTribunalTest -q

# Empacotamento do Uber-JAR executável (target/tribunal-cli.jar)
.\mvnw.cmd package -DskipTests -q
```
