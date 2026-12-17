---
name: feature-lifecycle-policy
description: Ciclo de vida obrigatório de features com validação estática, testes proporcionais ao risco e auditoria rápida de segurança (@audit-fast).
scope: universal
always_on: true
---

# Política de Ciclo de Vida de Features

1. **Estados Válidos:** Toda funcionalidade relevante em `.agent/features/` segue estritamente `Planejado` → `Em Andamento` → `Concluído`.
2. **Documentação Proporcional:**
   - Ajuste pequeno/pontual: nota breve no registro existente.
   - Feature relevante: especificação completa via `template-feature.md` (incluindo *Não-Objetivos*).
   - Decisão estrutural ou mudança de contrato: ADR em `.agent/decisions/`.
3. **Critérios de Saída (`Concluído`):**
   - Compilação limpa (`mvn compile -q` ou `./mvnw.cmd compile -q`) executada **exclusivamente** após alterações em código Java/`pom.xml` (nunca após edições apenas em `.md`).
   - Testes determinísticos proporcionais ao risco (RBT) verdes sem regressão.
   - Revisão diferencial de segurança (`@audit-fast`) concluída nos arquivos tocados.
   - Evidência verificável registrada antes de declarar conclusão.
4. **Retroalimentação no RAG:** Ao concluir um marco validado e reutilizável (feature com contrato estável, ADR aprovada ou troubleshooting resolvido), sintetizar e salvar no `rag-technical-memory` no formato de 4 blocos (sem segredos e sem boilerplate).
