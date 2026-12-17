---
name: infrastructure-change-policy
description: Governança para decisões estruturais, modo Greenfield vs. Brownfield, auditoria de bibliotecas e obrigatoriedade de ADR prévia.
scope: universal
always_on: true
---

# Política de Mudanças Estruturais e Dependências

1. **Modo Operacional Atual — Greenfield (com transição para Brownfield após ADR-001):**
   - Enquanto as decisões estruturais da stack estiverem em aberto, apresentar **Opção Recomendada** + **Alternativa Simplificada (KISS/YAGNI)** com trade-offs claros antes de adicionar dependências ao `pom.xml`.
   - Após aprovação e implementação da `ADR-001`, o repositório entra em **Inviolabilidade Arquitetural**: nunca introduzir frameworks ou bibliotecas concorrentes sem nova ADR aprovada pelo usuário.
2. **Protocolo de Auditoria de Bibliotecas:**
   - Reaproveitar APIs nativas da JDK 25 antes de adicionar dependências externas.
   - Pesquisar ativamente documentação oficial atualizada (`context7-mcp` prioritário) antes de recomendar ou fixar versões no `pom.xml`.
   - Evitar frameworks pesados (ex.: Spring Boot) em CLI determinística que exige startup rápido e footprint reduzido.
3. **Imutabilidade de ADRs:**
   - ADRs aprovadas em `.agent/decisions/` nunca são reescritas retroativamente; mudanças futuras criam nova ADR marcando a anterior como `Substituído por [ADR-XXX]` (e sincronizando `status: substituido` no `rag-technical-memory`).
4. **Gerenciador Oficial:**
   - Todas as dependências Java devem ser declaradas exclusivamente via `pom.xml` (Maven).
