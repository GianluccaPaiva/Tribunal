package br.tribunal.domain.dtos;

import br.tribunal.domain.exception.ContratoInvalidoException;

public record JulgamentoInput(NotasCriterios notasCriterios, FlagsEvidencias flagsEvidencias, PropostaMemoria propostaMemoria) {
    private static void validarCampos(String nome, Object campo) {
        if (campo == null) {
            throw new ContratoInvalidoException(nome + " não pode ser nulo");
        }
    }
    // construtor compacto
    public JulgamentoInput {
        validarCampos("Notas Criterios", notasCriterios);
        validarCampos("Flags Evidencias", flagsEvidencias);
        validarCampos("Proposta Memoria", propostaMemoria);
    }
}
