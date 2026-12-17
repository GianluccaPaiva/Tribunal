# Feature: [Nome da Funcionalidade]

- **Data de Registro:** AAAA-MM-DD
- **Status:** `[Planejado | Em Andamento | Concluído]`
- **Classificação de Risco (RBT):** `[Nível 1 (Cosmético/Docs) | Nível 2 (Lógica Pura / Domínio) | Nível 3 (Crítico / Contrato CLI / Gatekeeper RAG)]`
- **Comando de Validação:** `<mvnw|mvn> test -Dtest=<ClasseDeTeste> -q`

---

## 1. Visão Geral
Descreva de forma objetiva o que esta feature entrega e qual problema resolve dentro do Sistema de Tribunal Técnico.

## 2. Não-Objetivos (Non-Goals)
Liste explicitamente o que esta feature **NÃO** deve implementar para prevenir *feature creep* e acoplamento acidental.
- Exemplo: Não implementar integração HTTP/REST ou banco de dados local.

## 3. Contratos de Entrada / Saída (CLI / Skill / JSON)
- **Entrada esperada:** Schema JSON, flags CLI ou prompt estruturado.
- **Saída esperada:** JSON determinístico no `stdout`, logs exclusivamente em `stderr`, códigos de saída (`exit codes`) documentados.
- **Consistência arquitetural:** Alinhamento com `code-guidelines.md` e ADRs vigentes.

## 4. Ergonomia e Acessibilidade de Leitura (Saída para Humano e LLM)
- Formato escaneável, enxuto e previsível (economia de tokens na janela de contexto).
- Mensagens de erro claras, acionáveis e sem vazamento de stacktraces brutos no `stdout`.

## 5. Desempenho e Segurança
- Tempo de inicialização da JVM / CLI adequado ao uso interativo na Skill.
- Validação estrita de limites (notas `0–10`, tamanho máximo de payload, sanitização de inputs, proteção contra sobrescrita cega no RAG).
- Execução obrigatória de `@audit-fast` sobre o delta antes de marcar como `Concluído`.

## 6. Arquivos Tocados
| Arquivo | Tipo de Alteração | Responsabilidade |
|:---|:---|:---|
| `src/main/java/...` | Criado / Modificado | ... |
| `src/test/java/...` | Criado / Modificado | ... |

## 7. Matriz de Risco
| Componente Afetado | Risco | Mitigação |
|:---|:---|:---|
| Contrato JSON da Skill | Quebra de parsing | Testes de contrato + versionamento de schema |

## 8. Validação
- [ ] Compilação limpa (`mvn compile -q`)
- [ ] Testes unitários determinísticos verdes (JUnit 5, padrão AAA, `@Nested`)
- [ ] Revisão de segurança `@audit-fast` concluída sem achados abertos
- [ ] Sem regressões em funcionalidades existentes

## 9. Procedimento de Rollback
Passos exatos para reverter a alteração com segurança (ex.: `git revert <hash>` ou restauração dos arquivos listados na seção 6).
