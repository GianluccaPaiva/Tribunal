package br.tribunal.service;

import br.tribunal.domain.AcaoMemoria;
import br.tribunal.domain.dtos.DecisaoMemoria;
import br.tribunal.domain.dtos.PropostaMemoria;
import br.tribunal.domain.exception.ContratoInvalidoException;

public class GateKeeperMemoria {
    private static boolean estaVazio(String campo){
        return campo == null || campo.isBlank();
    }
    public DecisaoMemoria avaliar(PropostaMemoria proposta) {
        if (proposta == null) {
            throw new ContratoInvalidoException("Proposta não pode ser nula");
        }
        if (proposta.isAcao(AcaoMemoria.MANTER)) {
            return  DecisaoMemoria.autorizar(proposta.acaoMemoria());
        }

        if (estaVazio(proposta.categoria()) || estaVazio(proposta.titulo()) || estaVazio(proposta.conteudo())) {
            return  DecisaoMemoria.bloquear("Categoria, titulo ou conteúdo não podem ser nulos ou vazios");
        }
        if (proposta.isAcao(AcaoMemoria.SUBSTITUIR)) {
            if (estaVazio(proposta.referencia())) {
                return DecisaoMemoria.bloquear("SUBSTITUIR exige referência anterior válida");
            }
            if (proposta.statusVivenciados()) {
                return DecisaoMemoria.bloquear("Registro vivenciado exige confirmação explícita");
            }
        }
        return DecisaoMemoria.autorizar(proposta.acaoMemoria());
    }
}
