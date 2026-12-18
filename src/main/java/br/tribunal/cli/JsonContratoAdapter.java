package br.tribunal.cli;

import br.tribunal.domain.dtos.JulgamentoInput;
import br.tribunal.domain.dtos.VereditoOutput;
import br.tribunal.domain.exception.ContratoInvalidoException;
import br.tribunal.domain.exception.PayloadInvalidoException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonContratoAdapter {

    public static final int MAX_PAYLOAD_BYTES = 256 * 1024;

    private final ObjectMapper objectMapper;

    public JsonContratoAdapter(ObjectMapper objectMapper) {
        if (objectMapper == null) {
            throw new ContratoInvalidoException("ObjectMapper não pode ser nulo");
        }
        this.objectMapper = objectMapper;
    }

    public static JsonContratoAdapter padrao() {
        return new JsonContratoAdapter(new ObjectMapper());
    }

    public JulgamentoInput lerJulgamento(Path inputFile, InputStream stdin) {
        String jsonEntrada = lerTexto(inputFile, stdin);
        if (jsonEntrada.isBlank()) {
            throw new PayloadInvalidoException("Entrada JSON vazia.");
        }
        try {
            return objectMapper.readValue(jsonEntrada, JulgamentoInput.class);
        } catch (JsonProcessingException e) {
            throw new PayloadInvalidoException("JSON de entrada inválido: " + e.getOriginalMessage(), e);
        }
    }

    public String formatarVeredito(VereditoOutput output, boolean pretty) {
        if (output == null) {
            throw new ContratoInvalidoException("VereditoOutput não pode ser nulo");
        }
        try {
            return pretty
                    ? objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(output)
                    : objectMapper.writeValueAsString(output);
        } catch (JsonProcessingException e) {
            throw new PayloadInvalidoException("Falha ao serializar VereditoOutput: " + e.getOriginalMessage(), e);
        }
    }

    private String lerTexto(Path inputFile, InputStream stdin) {
        try {
            if (inputFile != null) {
                long tamanho = Files.size(inputFile);
                if (tamanho > MAX_PAYLOAD_BYTES) {
                    throw new PayloadInvalidoException("Arquivo de entrada excede o limite de " + MAX_PAYLOAD_BYTES + " bytes");
                }
                return Files.readString(inputFile, StandardCharsets.UTF_8);
            }

            if (stdin == null) {
                throw new ContratoInvalidoException("InputStream de entrada não pode ser nulo");
            }
            byte[] bytes = stdin.readNBytes(MAX_PAYLOAD_BYTES + 1);
            if (bytes.length > MAX_PAYLOAD_BYTES) {
                throw new PayloadInvalidoException("Payload em stdin excede o limite de " + MAX_PAYLOAD_BYTES + " bytes");
            }
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PayloadInvalidoException("Falha de leitura da entrada: " + e.getMessage(), e);
        }
    }
}
