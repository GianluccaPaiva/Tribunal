package br.tribunal.domain.dtos;

import br.tribunal.domain.AcaoMemoria;

public record DecisaoMemoria(AcaoMemoria acaoMemoriaAutorizada, boolean bloqueada, String motivoBloqueioMemoria) {
    // construtor compacto
    public DecisaoMemoria {
        if (acaoMemoriaAutorizada == null) {
            throw new IllegalArgumentException("Ação Memória não pode ser nula");
        }
            if (bloqueada && (motivoBloqueioMemoria == null ||
                    motivoBloqueioMemoria.isBlank())) {
                throw new IllegalArgumentException("Motivo de bloqueio não pode ser nulo ou vazio");
            }
    }
    public static DecisaoMemoria autorizar(AcaoMemoria acaoMemoriaAutorizada) {
        return new DecisaoMemoria(acaoMemoriaAutorizada, false, null);
    }
    public  static  DecisaoMemoria bloquear(String motivoBloqueioMemoria) {
        return new DecisaoMemoria(AcaoMemoria.MANTER, true, motivoBloqueioMemoria);
    }
}
