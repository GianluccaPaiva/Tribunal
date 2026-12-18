package br.tribunal.cli;

import br.tribunal.domain.PerfilTribunal;
import br.tribunal.domain.dtos.JulgamentoInput;
import br.tribunal.domain.dtos.VereditoOutput;
import br.tribunal.domain.exception.ContratoInvalidoException;
import br.tribunal.domain.exception.TribunalException;
import br.tribunal.service.CartorioTribunal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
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

    private final JsonContratoAdapter contratoAdapter;
    private final InputStream in;
    private final PrintStream out;

    @Option(names = {"-i", "--input"}, description = "Caminho do arquivo JSON de entrada (se omitido, lê de stdin)")
    private Path inputFile;

    @Option(names = {"-p", "--pretty"}, description = "Formata o JSON de saída com indentação")
    private boolean pretty;

    @Option(names = {"--perfil"}, defaultValue = "PADRAO",
            description = "Perfil de rigor do julgamento: ${COMPLETION-CANDIDATES} (padrão: ${DEFAULT-VALUE})")
    private PerfilTribunal perfil = PerfilTribunal.PADRAO;

    public TribunalCli(JsonContratoAdapter contratoAdapter, InputStream in, PrintStream out) {
        if (contratoAdapter == null || in == null || out == null) {
            throw new ContratoInvalidoException("Dependências do TribunalCli não podem ser nulas");
        }
        this.contratoAdapter = contratoAdapter;
        this.in = in;
        this.out = out;
    }

    public static TribunalCli padrao() {
        return comStreams(
                System.in,
                new PrintStream(System.out, true, StandardCharsets.UTF_8)
        );
    }

    public static TribunalCli comStreams(InputStream in, PrintStream out) {
        return new TribunalCli(JsonContratoAdapter.padrao(), in, out);
    }

    @Override
    public Integer call() {
        try {
            JulgamentoInput input = contratoAdapter.lerJulgamento(inputFile, in);
            CartorioTribunal cartorio = CartorioTribunal.comPerfil(perfil);
            VereditoOutput output = cartorio.julgar(input);
            out.println(contratoAdapter.formatarVeredito(output, pretty));
            return 0;
        } catch (TribunalException e) {
            log.error("Falha no Cartório Tribunal: {}", e.getMessage());
            return 1;
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(TribunalCli.padrao()).execute(args);
        System.exit(exitCode);
    }
}
