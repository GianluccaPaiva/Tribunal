package br.tribunal.cli;

import br.tribunal.domain.dtos.JulgamentoInput;
import br.tribunal.domain.dtos.VereditoOutput;
import br.tribunal.service.CartorioTribunal;
import br.tribunal.service.GateKeeperMemoria;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(
        name = "tribunal",
        mixinStandardHelpOptions = true,
        version = "1.0",
        description = "Cartório determinístico do Sistema de Tribunal Técnico"
)
public class TribunalCli implements Callable<Integer> {

    private static final Logger log = LoggerFactory.getLogger(TribunalCli.class);
    static final int MAX_PAYLOAD_BYTES = 256 * 1024;

    private final CartorioTribunal cartorio;
    private final ObjectMapper objectMapper;
    private final InputStream in;
    private final PrintStream out;

    @Option(names = {"-i", "--input"}, description = "Caminho do arquivo JSON de entrada (se omitido, lê de stdin)")
    private Path inputFile;

    @Option(names = {"-p", "--pretty"}, description = "Formata o JSON de saída com indentação")
    private boolean pretty;

    public TribunalCli() {
        this(
                new CartorioTribunal(new GateKeeperMemoria()),
                new ObjectMapper(),
                System.in,
                new PrintStream(System.out, true, StandardCharsets.UTF_8)
        );
    }

    public TribunalCli(CartorioTribunal cartorio, ObjectMapper objectMapper, InputStream in, PrintStream out) {
        if (cartorio == null || objectMapper == null || in == null || out == null) {
            throw new IllegalArgumentException("Dependências do TribunalCli não podem ser nulas");
        }
        this.cartorio = cartorio;
        this.objectMapper = objectMapper;
        this.in = in;
        this.out = out;
    }

    @Override
    public Integer call() {
        try {
            String jsonEntrada = lerEntrada();
            if (jsonEntrada.isBlank()) {
                log.error("Entrada JSON vazia.");
                return 1;
            }

            JulgamentoInput input = objectMapper.readValue(jsonEntrada, JulgamentoInput.class);
            VereditoOutput output = cartorio.julgar(input);

            String jsonSaida = pretty
                    ? objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(output)
                    : objectMapper.writeValueAsString(output);

            out.println(jsonSaida);
            return 0;
        } catch (JsonProcessingException e) {
            log.error("JSON de entrada inválido: {}", e.getOriginalMessage());
            return 1;
        } catch (IllegalArgumentException e) {
            log.error("Erro de validação do julgamento: {}", e.getMessage());
            return 1;
        } catch (IOException e) {
            log.error("Falha de leitura da entrada: {}", e.getMessage());
            return 1;
        }
    }

    private String lerEntrada() throws IOException {
        if (inputFile != null) {
            long tamanho = Files.size(inputFile);
            if (tamanho > MAX_PAYLOAD_BYTES) {
                throw new IllegalArgumentException("Arquivo de entrada excede o limite de " + MAX_PAYLOAD_BYTES + " bytes");
            }
            return Files.readString(inputFile, StandardCharsets.UTF_8);
        }

        byte[] bytes = in.readNBytes(MAX_PAYLOAD_BYTES + 1);
        if (bytes.length > MAX_PAYLOAD_BYTES) {
            throw new IllegalArgumentException("Payload em stdin excede o limite de " + MAX_PAYLOAD_BYTES + " bytes");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new TribunalCli()).execute(args);
        System.exit(exitCode);
    }
}
