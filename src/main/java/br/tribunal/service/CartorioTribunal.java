package br.tribunal.service;

import br.tribunal.domain.PerfilTribunal;
import br.tribunal.domain.Veredito;
import br.tribunal.domain.dtos.*;
import br.tribunal.domain.exception.ContratoInvalidoException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CartorioTribunal {

    private final GateKeeperMemoria gateKeeperMemoria;
    private final PoliticaJulgamento politica;

    public CartorioTribunal(GateKeeperMemoria gateKeeperMemoria) {
        this(gateKeeperMemoria, PerfilTribunal.PADRAO.politica());
    }

    public CartorioTribunal(GateKeeperMemoria gateKeeperMemoria, PoliticaJulgamento politica) {
        if (gateKeeperMemoria == null) {
            throw new ContratoInvalidoException("GateKeeperMemoria não pode ser nulo");
        }
        if (politica == null) {
            throw new ContratoInvalidoException("PoliticaJulgamento não pode ser nula");
        }
        this.gateKeeperMemoria = gateKeeperMemoria;
        this.politica = politica;
    }

    public static CartorioTribunal padrao() {
        return comPerfil(PerfilTribunal.PADRAO);
    }

    public static CartorioTribunal comPerfil(PerfilTribunal perfil) {
        if (perfil == null) {
            throw new ContratoInvalidoException("PerfilTribunal não pode ser nulo");
        }
        return new CartorioTribunal(new GateKeeperMemoria(), perfil.politica());
    }

    private BigDecimal calcularScoreFinal(NotasCriterios notasCriterios) {
        return notasCriterios.escopo().multiply(politica.pesoEscopo())
                .add(notasCriterios.risco().multiply(politica.pesoRisco()))
                .add(notasCriterios.custo().multiply(politica.pesoCusto()))
                .add(notasCriterios.maturidade().multiply(politica.pesoMaturidade()))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private ResultadoVeredito definirVeredito(BigDecimal score, FlagsEvidencias flagsEvidencias) {
        if (!flagsEvidencias.evidenciaForte()) {
            return ResultadoVeredito.semVeto(Veredito.ADIAR_POC);
        }
        Veredito vereditoBase;
        if (score.compareTo(politica.corteAprovado()) >= 0) {
            vereditoBase = Veredito.APROVADO;
        } else if (score.compareTo(politica.corteCondicoes()) >= 0) {
            vereditoBase = Veredito.APROVADO_COM_CONDICOES;
        } else {
            vereditoBase = Veredito.REPROVADO;
        }
        if (vereditoBase == Veredito.APROVADO && flagsEvidencias.ambienteAtivo() && !flagsEvidencias.documentacaoAtiva()) {
            return ResultadoVeredito.comVeto(Veredito.APROVADO_COM_CONDICOES);
        }
        return ResultadoVeredito.semVeto(vereditoBase);
    }

    public VereditoOutput julgar(JulgamentoInput input) {
        if (input == null) {
            throw new ContratoInvalidoException("JulgamentoInput não pode ser nulo");
        }
        BigDecimal scoreFinal = calcularScoreFinal(input.notasCriterios());
        ResultadoVeredito resultado = definirVeredito(scoreFinal, input.flagsEvidencias());
        DecisaoMemoria decisao = gateKeeperMemoria.avaliar(input.propostaMemoria());
        return VereditoOutput.factoryVereditoOutput(scoreFinal, resultado.veredito(), resultado.vetoAplicado(), decisao);
    }
}
