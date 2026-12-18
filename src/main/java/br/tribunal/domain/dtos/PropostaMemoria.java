package br.tribunal.domain.dtos;

import br.tribunal.domain.AcaoMemoria;
import br.tribunal.domain.exception.ContratoInvalidoException;

public record PropostaMemoria(AcaoMemoria acaoMemoria, String referencia, boolean statusVivenciados, String categoria,
                              String titulo, String conteudo) {
    // construtor compacto
    public PropostaMemoria {
        if (acaoMemoria == null) {
            throw new ContratoInvalidoException("Ação Memória não pode ser nula");
        }
    }

    public boolean isAcao(AcaoMemoria acao) {
        return this.acaoMemoria == acao;
    }
}
