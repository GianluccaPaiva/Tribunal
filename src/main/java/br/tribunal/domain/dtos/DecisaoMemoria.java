package br.tribunal.domain.dtos;

import br.tribunal.domain.AcaoMemoria;
import br.tribunal.domain.exception.ContratoInvalidoException;

public record DecisaoMemoria(AcaoMemoria acaoMemoriaAutorizada, boolean bloqueada, String motivoBloqueioMemoria) {
    // construtor compacto
    public DecisaoMemoria {
        if (acaoMemoriaAutorizada == null) {
            throw new ContratoInvalidoException("Ação Memória não pode ser nula");
        }
        if (bloqueada && (motivoBloqueioMemoria == null || motivoBloqueioMemoria.isBlank())) {
            throw new ContratoInvalidoException("Motivo de bloqueio não pode ser nulo ou vazio");
        }
    }
    public static DecisaoMemoria autorizar(AcaoMemoria acaoMemoriaAutorizada) {
        return new DecisaoMemoria(acaoMemoriaAutorizada, false, null);
    }
    public  static  DecisaoMemoria bloquear(String motivoBloqueioMemoria) {
        return new DecisaoMemoria(AcaoMemoria.MANTER, true, motivoBloqueioMemoria);
    }
}
