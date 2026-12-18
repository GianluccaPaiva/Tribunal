package br.tribunal.domain.dtos;

import br.tribunal.domain.Veredito;

public record ResultadoVeredito(Veredito veredito, boolean vetoAplicado) {
    public ResultadoVeredito {
        if (veredito == null) {
            throw new IllegalArgumentException("Veredito não pode ser nulo");
        }
    }

    public static ResultadoVeredito semVeto(Veredito veredito) {
        return new ResultadoVeredito(veredito, false);
    }

    public static ResultadoVeredito comVeto(Veredito veredito) {
        return new ResultadoVeredito(veredito, true);
    }
}
