package br.tribunal.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TribunalCli — Contrato CLI (Picocli + Jackson + stdout/stderr)")
class TribunalCliTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String JSON_APROVADO_VALIDO = """
            {
              "notasCriterios": {
                "escopo": 8.0,
                "risco": 8.0,
                "custo": 7.5,
                "maturidade": 8.5
              },
              "flagsEvidencias": {
                "ambienteAtivo": false,
                "documentacaoAtiva": false,
                "evidenciaForte": true
              },
              "propostaMemoria": {
                "acaoMemoria": "MANTER",
                "referencia": null,
                "statusVivenciados": false,
                "categoria": null,
                "titulo": null,
                "conteudo": null
              }
            }
            """;

    private record ExecucaoCli(int exitCode, String stdout) {}

    private ExecucaoCli executar(String stdinContent, String... args) {
        var in = new ByteArrayInputStream(stdinContent.getBytes(StandardCharsets.UTF_8));
        var outBuffer = new ByteArrayOutputStream();
        var out = new PrintStream(outBuffer, true, StandardCharsets.UTF_8);

        var cli = TribunalCli.comStreams(in, out);
        int exitCode = new CommandLine(cli).execute(args);

        return new ExecucaoCli(exitCode, outBuffer.toString(StandardCharsets.UTF_8).trim());
    }

    @Nested
    @DisplayName("Fluxos de Sucesso (stdin e --input)")
    class SucessoTests {

        @Test
        @DisplayName("Deve ler JSON via stdin e emitir apenas JSON UTF-8 válido no stdout")
        void deveJulgarViaStdin() throws Exception {
            var resultado = executar(JSON_APROVADO_VALIDO);

            assertEquals(0, resultado.exitCode());
            JsonNode node = MAPPER.readTree(resultado.stdout());
            assertTrue(resultado.stdout().contains("\"scoreFinal\":8.00"), "JSON deve preservar escala 2 casas (8.00)");
            assertEquals("APROVADO", node.get("veredito").asText());
            assertFalse(node.get("vetoAplicado").asBoolean());
            assertEquals("MANTER", node.get("acaoMemoriaAutorizada").asText());
            assertFalse(node.get("memoriaBloqueada").asBoolean());
        }

        @Test
        @DisplayName("Deve ler JSON via flag --input e formatar saída com --pretty")
        void deveJulgarViaArquivoComPretty(@TempDir Path tempDir) throws Exception {
            Path arquivo = tempDir.resolve("entrada.json");
            Files.writeString(arquivo, JSON_APROVADO_VALIDO, StandardCharsets.UTF_8);

            var resultado = executar("", "--input", arquivo.toString(), "--pretty");

            assertEquals(0, resultado.exitCode());
            assertTrue(resultado.stdout().contains("\n"), "Saída --pretty deve conter quebras de linha");
            JsonNode node = MAPPER.readTree(resultado.stdout());
            assertEquals("APROVADO", node.get("veredito").asText());
        }

        @Test
        @DisplayName("Deve aplicar --perfil RIGOROSO via flag do Picocli")
        void deveAplicarPerfilRigorosoViaCli() throws Exception {
            String jsonNota78 = JSON_APROVADO_VALIDO
                    .replace("\"escopo\": 8.0", "\"escopo\": 7.8")
                    .replace("\"risco\": 8.0", "\"risco\": 7.8")
                    .replace("\"custo\": 7.5", "\"custo\": 7.8")
                    .replace("\"maturidade\": 8.5", "\"maturidade\": 7.8");

            var resultado = executar(jsonNota78, "--perfil", "RIGOROSO");

            assertEquals(0, resultado.exitCode());
            JsonNode node = MAPPER.readTree(resultado.stdout());
            assertEquals("APROVADO_COM_CONDICOES", node.get("veredito").asText());
        }
    }

    @Nested
    @DisplayName("Tratamento de Erros e Isolamento de stdout")
    class ErrosTests {

        @Test
        @DisplayName("Deve retornar exit code 1 e manter stdout vazio quando JSON for inválido")
        void deveRejeitarJsonInvalidoSemSujarStdout() {
            var resultado = executar("{ json quebrado");

            assertEquals(1, resultado.exitCode());
            assertTrue(resultado.stdout().isEmpty(), "stdout deve permanecer vazio em caso de erro");
        }

        @Test
        @DisplayName("Deve retornar exit code 1 quando entrada estiver vazia")
        void deveRejeitarEntradaVazia() {
            var resultado = executar("   ");

            assertEquals(1, resultado.exitCode());
            assertTrue(resultado.stdout().isEmpty());
        }

        @Test
        @DisplayName("Deve retornar exit code 1 quando nota estiver fora da faixa [0, 10]")
        void deveRejeitarNotaForaDaFaixa() {
            String jsonNotaInvalida = JSON_APROVADO_VALIDO.replace("\"escopo\": 8.0", "\"escopo\": 15.0");

            var resultado = executar(jsonNotaInvalida);

            assertEquals(1, resultado.exitCode());
            assertTrue(resultado.stdout().isEmpty());
        }

        @Test
        @DisplayName("Deve retornar exit code 1 quando payload exceder o limite de segurança")
        void deveRejeitarPayloadAcimaDoLimite() {
            String gigante = " ".repeat(JsonContratoAdapter.MAX_PAYLOAD_BYTES + 10);

            var resultado = executar(gigante);

            assertEquals(1, resultado.exitCode());
            assertTrue(resultado.stdout().isEmpty());
        }
    }
}
