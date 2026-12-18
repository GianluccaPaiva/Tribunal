package br.tribunal.service;

import br.tribunal.domain.Veredito;
import br.tribunal.domain.dtos.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CartorioTribunal {
    private static final BigDecimal PESO_ESCOPO = new BigDecimal("0.30");
    private static final BigDecimal PESO_RISCO = new BigDecimal("0.30");
    private static final BigDecimal PESO_CUSTO = new BigDecimal("0.20");
    private static final BigDecimal PESO_MATURIDADE = new BigDecimal("0.20");
    private static final BigDecimal CORTE_APROVADO = new BigDecimal("7.50");
    private static final BigDecimal CORTE_RESTRICOES = new BigDecimal("5.00");

    private final GateKeeperMemoria gateKeeperMemoria;

    public CartorioTribunal(GateKeeperMemoria gateKeeperMemoria) {
        if (gateKeeperMemoria == null) {
            throw new IllegalArgumentException("GateKeeperMemoria não pode ser nulo");
        }
        this.gateKeeperMemoria = gateKeeperMemoria;
    }

    private BigDecimal calcularScoreFinal(NotasCriterios notasCriterios) {
        return notasCriterios.escopo().multiply(PESO_ESCOPO)
                .add(notasCriterios.risco().multiply(PESO_RISCO))
                .add(notasCriterios.custo().multiply(PESO_CUSTO))
                .add(notasCriterios.maturidade().multiply(PESO_MATURIDADE))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private ResultadoVeredito definirVeredito(BigDecimal score, FlagsEvidencias flagsEvidencias) {
        if (!flagsEvidencias.evidenciaForte()) {
            return ResultadoVeredito.semVeto(Veredito.ADIAR_POC);
        }
        Veredito vereditoBase;
        if (score.compareTo(CORTE_APROVADO) >= 0) {
            vereditoBase = Veredito.APROVADO;
        } else if (score.compareTo(CORTE_RESTRICOES) >= 0) {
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
            throw new IllegalArgumentException("JulgamentoInput não pode ser nulo");
        }
        BigDecimal scoreFinal = calcularScoreFinal(input.notasCriterios());
        ResultadoVeredito resultado = definirVeredito(scoreFinal, input.flagsEvidencias());
        DecisaoMemoria decisao = gateKeeperMemoria.avaliar(input.propostaMemoria());
        return VereditoOutput.factoryVereditoOutput(scoreFinal, resultado.veredito(), resultado.vetoAplicado(), decisao);
    }
}
