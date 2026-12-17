package br.tribunal.domain.dtos;

import br.tribunal.domain.AcaoMemoria;
import br.tribunal.domain.Veredito;

import java.math.BigDecimal;

public record VereditoOutput(BigDecimal scoreFinal, Veredito veredito, boolean vetoAplicado, AcaoMemoria acaoMemoriaAutorizada,
                             boolean memoriaBloqueada, String motivoBloqueioMemoria){
    private static void validarCampos(String nome, Object campo) {
        if (campo == null) {
            throw new IllegalArgumentException(nome + " não pode ser nulo");
        }
    }
    public VereditoOutput{
        validarCampos("Score Final", scoreFinal);
        validarCampos("Veredito", veredito);
        validarCampos("acaoMemoria", acaoMemoriaAutorizada);
    }
}
