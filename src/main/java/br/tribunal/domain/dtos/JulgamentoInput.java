package br.tribunal.domain.dtos;

public record JulgamentoInput(NotasCriterios notasCriterios, FlagsEvidencias flagsEvidencias, PropostaMemoria propostaMemoria) {
    private static void validarCampos(String nome, Object campo) {
        if (campo == null) {
            throw new IllegalArgumentException(nome + " não pode ser nulo");
        }
    }
    // construtor compacto
    public JulgamentoInput {
        validarCampos("Notas Criterios", notasCriterios);
        validarCampos("Flags Evidencias", flagsEvidencias);
        validarCampos("Proposta Memoria", propostaMemoria);
    }
}
