package br.tribunal.domain.dtos;

import br.tribunal.domain.AcaoMemoria;
import br.tribunal.domain.Veredito;
import br.tribunal.domain.exception.ContratoInvalidoException;

import java.math.BigDecimal;

public record VereditoOutput(BigDecimal scoreFinal, Veredito veredito, boolean vetoAplicado, AcaoMemoria acaoMemoriaAutorizada,
                             boolean memoriaBloqueada, String motivoBloqueioMemoria){
    private static void validarCampos(String nome, Object campo) {
        if (campo == null) {
            throw new ContratoInvalidoException(nome + " não pode ser nulo");
        }
    }
    public VereditoOutput{
        validarCampos("Score Final", scoreFinal);
        validarCampos("Veredito", veredito);
        validarCampos("acaoMemoria", acaoMemoriaAutorizada);
    }
    public static VereditoOutput factoryVereditoOutput(BigDecimal scoreFinal, Veredito veredito, boolean vetoAplicado, DecisaoMemoria decisaoMemoria) {
        validarCampos("Decisão Memória", decisaoMemoria);
        return new VereditoOutput(scoreFinal, veredito, vetoAplicado, decisaoMemoria.acaoMemoriaAutorizada(), decisaoMemoria.bloqueada(), decisaoMemoria.motivoBloqueioMemoria());
    }
}
