package br.tribunal.domain.dtos;

import br.tribunal.domain.Veredito;
import br.tribunal.domain.exception.ContratoInvalidoException;

public record ResultadoVeredito(Veredito veredito, boolean vetoAplicado) {
    public ResultadoVeredito {
        if (veredito == null) {
            throw new ContratoInvalidoException("Veredito não pode ser nulo");
        }
    }

    public static ResultadoVeredito semVeto(Veredito veredito) {
        return new ResultadoVeredito(veredito, false);
    }

    public static ResultadoVeredito comVeto(Veredito veredito) {
        return new ResultadoVeredito(veredito, true);
    }
}
