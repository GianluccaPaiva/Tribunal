---
name: reporting-policy
description: Padrão de relatórios de sessão e auditorias profundas (@audit-deep) sem versionamento no Git.
scope: universal
always_on: true
---

# Política de Relatórios e Artefatos Temporários

1. **Relatórios de Sessão e Auditoria Profunda:**
   - Quando solicitados explicitamente (`@audit-deep` ou relatório de encerramento), salvar em `relatorios/<mes-ano>/` (nunca commitar no Git).
2. **Dossiê Temporário do Tribunal (Modo 2 req):**
   - O arquivo temporário de contexto compartilhado entre Fase 1 (Debate) e Fase 2 (Juiz em sessão limpa) deve residir exclusivamente em `.agent/tmp/dossie_atual.md`.
   - Deve ser sobrescrito a cada julgamento em Modo 2 req (nunca acumular histórico em disco) e permanecer listado no `.gitignore`.
3. **Sem Ruído em Entregas Rotineiras:**
   - Tarefas rotineiras não geram arquivos extras em `relatorios/`; o resumo conciso na resposta e o registro proporcional em `.agent/` são suficientes.
