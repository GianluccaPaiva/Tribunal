# Troubleshooting: Erros de Build Maven no Windows Sandbox, XML e Jackson `BigDecimal`

- **Data:** 2026-12-17
- **Ambiente:** Windows / JDK 25 LTS (Temurin 25.0.5.1) / Maven Wrapper 3.9.11
- **Severidade:** `Média`
- **Status:** `Resolvido`

---

## 1. Descrição dos Sintomas e Erros

### Erro A — Acesso negado em `C:\Users\gianl\.m2` durante download inicial no Sandbox
1. `mvn test-compile -q` (primeira resolução de dependências):
   ```text
   [ERROR] java.nio.file.AccessDeniedException: C:\Users\gianl\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.23.1
   ```
2. `.\mvnw.cmd test` (primeira execução do Maven Wrapper):
   ```text
   New-Item : O acesso ao caminho 'apache-maven-3.9.11' foi negado.
   Cannot start maven from wrapper
   ```
3. `.\mvnw.cmd package -DskipTests -q` (primeira execução do `maven-shade-plugin`):
   ```text
   [ERROR] java.io.FileNotFoundException: C:\Users\gianl\.m2\repository\org\apache\commons\commons-compress\1.26.2\commons-compress-1.26.2.jar.lastUpdated (Acesso negado)
   ```

### Erro B — Comentário XML inválido no `pom.xml`
```text
[FATAL] Non-parseable POM C:\Users\gianl\tribunal\pom.xml: in comment after two dashes (--) next character must be > not h
```

### Erro C — `ObjectMapper.readTree()` perdendo zeros à direita de `BigDecimal` em testes CLI
```text
org.opentest4j.AssertionFailedError: expected: <8.00> but was: <8.0>
```

---

## 2. Causas Raiz
- **Erro A:** O sandbox restrito bloqueia acesso à rede e escrita fora do diretório do workspace (como `C:\Users\gianl\.m2\repository` e `C:\Users\gianl\.m2\wrapper\dists`). Quando uma dependência, plugin ou distribuição do wrapper ainda não está em cache local, o Maven falha com `AccessDeniedException` / `PermissionDenied`.
- **Erro B:** A especificação XML 1.0 proíbe a sequência dupla de hífens (`--`) dentro de comentários `<!-- ... -->` (ocorrido ao escrever `--help` em um comentário do `pom.xml`).
- **Erro C:** Por padrão, `ObjectMapper.readTree(json)` desserializa números decimais como `DoubleNode`, normalizando `8.00` para `8.0` em `.asText()` — mesmo quando o JSON bruto emitido pelo `VereditoOutput` manteve corretamente `"scoreFinal":8.00`.

---

## 3. Soluções Definitivas
- **Erro A:** Executar **apenas** o comando de download/cache inicial fora do sandbox (`test-compile`, `wrapper:wrapper`, `package`). Após o cache em `~/.m2` estar populado, `.\mvnw.cmd compile -q` e `.\mvnw.cmd test -q` executam 100% dentro do sandbox offline sem falhas.
- **Erro B:** Remover `--` de comentários XML no `pom.xml` (ex.: substituir `--help` por `ajuda`).
- **Erro C:** Nos testes de contrato CLI (`TribunalCliTest`), validar a escala exata diretamente no JSON bruto (`stdout.contains("\"scoreFinal\":8.00")`) ou ativar `DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS` no `ObjectMapper` de teste.

---

## 4. Solução Alternativa (Workaround)
- Para builds totalmente offline após popular o cache, usar `.\mvnw.cmd -o test -q`.

---

## 5. Prevenção
- Sempre que adicionar uma nova dependência ou plugin no `pom.xml`, prever o aquecimento único do cache `~/.m2` antes de rodar o ciclo de testes no sandbox.
- Nunca incluir flags CLI com `--` (ex.: `--help`, `--input`) dentro de comentários XML (`<!-- ... -->`).
- Em asserções JSON envolvendo `BigDecimal` com escala fixa (`.setScale(2, HALF_UP)`), nunca confiar em `readTree(...).asText()` sem `USE_BIG_DECIMAL_FOR_FLOATS` ou verificação da string JSON.
