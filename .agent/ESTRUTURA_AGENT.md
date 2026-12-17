# 🧭 Guia Rápido da Estrutura `.agent/` (`ESTRUTURA_AGENT.md`)

> Guia visual de bolso para consulta humana sobre como a governança do projeto `tribunal` está organizada.

## O que fica em cada pasta

| Pasta / Arquivo | Para que serve | Quando atualizar |
|:---|:---|:---|
| `AGENTS.md` (raiz) | Ponto de entrada universal para agentes de IA | Ao mudar stack, comando oficial de build ou regra crítica |
| `.agent/INICIALIZACAO.md` | Índice mestre de contexto, features e comandos | Ao criar/concluir feature ou ADR |
| `.agent/rules/` | Políticas contínuas (ciclo de vida, testes, segurança, Java 25) | Quando surgir novo guardrail reutilizável |
| `.agent/features/` | Contratos e escopo de cada funcionalidade (com *Não-Objetivos*) | Antes de codar uma feature relevante |
| `.agent/decisions/` | ADRs imutáveis + Anti-Decisões descartadas | Em toda decisão estrutural ou mudança de dependência |
| `.agent/troubleshooting/` | Sintoma, causa raiz e correção definitiva de erros | Após resolver bug de ambiente/build/runtime |
| `.agent/tmp/dossie_atual.md` | Arquivo único sobrescrevível para Modo 2 req do Tribunal | Gerado automaticamente em julgamentos isolados (gitignored) |
| `relatorios/<mes-ano>/` | Auditorias profundas (`@audit-deep`) ou relatórios sob demanda | Apenas sob pedido explícito (gitignored) |

## Nomenclatura Recomendada
- Pastas e arquivos Markdown em `.agent/`: sempre `kebab-case` (ex.: `cartorio-tribunal-cli.md`).
- ADRs numeradas sequencialmente: `ADR-001-titulo-curto.md`.

## Fluxo de Trabalho
```mermaid
flowchart LR
    A["1. Consultar RAG + Context7"] --> B["2. Alinhar ADR / Spec"]
    B --> C["3. Implementar Java 25 + Testes JUnit 5"]
    C --> D["4. Validar mvn compile + test"]
    D --> E["5. @audit-fast no delta"]
    E --> F["6. Marcar Concluído + Salvar no RAG"]
```

## Hierarquia de Autoridade
`AGENTS.md` > `.agent/rules/` > `.agent/INICIALIZACAO.md` > `README.md`
