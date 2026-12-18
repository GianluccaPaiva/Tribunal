# 🌐 Guia de Instalação Global da Skill `tribunal-tecnico` (Antigravity)

Este guia mostra como instalar e validar a Skill **`tribunal-tecnico`** globalmente no Antigravity para usá-la em **qualquer projeto** (Desktop ou Notebook, Windows ou Linux/macOS), conectada ao Cartório Determinístico Java (`target/tribunal-cli.jar`).

---

## 1. Pré-requisitos
1. **JDK 25+** instalada (`java -version`).
2. **Repositório `tribunal` clonado localmente** e Uber-JAR compilado.
3. **MCPs recomendados configurados no Antigravity:**
   - `rag-technical-memory` (memória técnica pessoal local/Neon)
   - `context7` (documentação oficial atualizada de bibliotecas/frameworks)

---

## 2. Compilar o Uber-JAR do Cartório (`target/tribunal-cli.jar`)

Na raiz do repositório `tribunal`:

### Windows (PowerShell)
```powershell
.\mvnw.cmd test -q
.\mvnw.cmd package -DskipTests -q
java -jar target\tribunal-cli.jar --help
```

### Linux / macOS (Bash/Zsh)
```bash
./mvnw test -q
./mvnw package -DskipTests -q
java -jar target/tribunal-cli.jar --help
```

Saída esperada:
```text
Usage: tribunal [-hpV] [-i=<inputFile>] [--perfil=<perfil>]
Cartório determinístico do Sistema de Tribunal Técnico
```

---

## 3. Instalar a Skill Globalmente no Antigravity

Copie a pasta completa `skills/tribunal-tecnico/` (incluindo `SKILL.md` e `references/`) para o diretório global de skills do Antigravity:

### Windows (PowerShell)
```powershell
$DEST = "$env:USERPROFILE\.gemini\config\skills\tribunal-tecnico"
New-Item -ItemType Directory -Force -Path $DEST | Out-Null
Copy-Item -Path ".\skills\tribunal-tecnico\*" -Destination $DEST -Recurse -Force
```

### Linux / macOS (Bash/Zsh)
```bash
DEST="$HOME/.gemini/config/skills/tribunal-tecnico"
mkdir -p "$DEST"
cp -R ./skills/tribunal-tecnico/* "$DEST/"
```

Verifique que os 3 arquivos estão presentes no destino global:
- `tribunal-tecnico/SKILL.md`
- `tribunal-tecnico/references/prompts-agentes.md`
- `tribunal-tecnico/references/arquitetura-tools-e-agentes.md`

---

## 4. Configurar Portabilidade entre Máquinas (`TRIBUNAL_JAR`)

A Skill usa `C:/Users/gianl/tribunal/target/tribunal-cli.jar` como fallback padrão. Se o repositório `tribunal` estiver em outro caminho (ex.: no Notebook ou no Linux/WSL), defina a variável de ambiente **`TRIBUNAL_JAR`**:

### Windows (PowerShell — persistente para o usuário)
```powershell
[Environment]::SetEnvironmentVariable("TRIBUNAL_JAR", "D:\dev\tribunal\target\tribunal-cli.jar", "User")
```
*(Abra um novo terminal / reinicie o Antigravity para herdar a variável.)*

### Linux / macOS (`~/.bashrc` ou `~/.zshrc`)
```bash
export TRIBUNAL_JAR="$HOME/projetos/tribunal/target/tribunal-cli.jar"
```

---

## 5. Como Validar a Instalação Global

1. **Verificação rápida do JAR + diretório temporário do SO (sem sujar projetos):**
   ```powershell
   $TMP = Join-Path $env:TEMP "tribunal"
   New-Item -ItemType Directory -Force -Path $TMP | Out-Null
   '{"notasCriterios":{"escopo":8,"risco":8,"custo":8,"maturidade":8},"flagsEvidencias":{"ambienteAtivo":false,"documentacaoAtiva":false,"evidenciaForte":true},"propostaMemoria":{"acaoMemoria":"MANTER","referencia":null,"statusVivenciados":false,"categoria":null,"titulo":null,"conteudo":null}}' | Set-Content -Encoding UTF8 "$TMP\teste_global.json"
   $JAR = if ($env:TRIBUNAL_JAR) { $env:TRIBUNAL_JAR } else { "C:/Users/gianl/tribunal/target/tribunal-cli.jar" }
   java -jar $JAR --input "$TMP\teste_global.json" --perfil PADRAO --pretty
   ```
   Deve retornar `exit code 0` e JSON com `"scoreFinal" : 8.00` e `"veredito" : "APROVADO"`.

2. **Teste em qualquer outro workspace no Antigravity:**
   - Abra outro projeto no Antigravity e peça: *"Acione o Tribunal Técnico para avaliar a ideia X antes de codar"*.
   - Confirme que a resposta abre com o **Cabeçalho de Transparência** (`Modo Acionado`, `Perfil CLI`, `Motivo da Triagem`, `Método Executado`), executa o `tribunal-cli.jar` e encerra com **`# Resumo`**.

---

## 6. Como Atualizar Após Novas Melhorias no Repositório
Sempre que atualizar o código Java ou os arquivos em `skills/tribunal-tecnico/`:
1. Reempacote o JAR: `.\mvnw.cmd package -DskipTests -q`
2. Re-execute o comando de cópia da Seção 3 para sincronizar a pasta global.
