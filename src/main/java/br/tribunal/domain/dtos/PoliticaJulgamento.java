package br.tribunal.domain.dtos;

import br.tribunal.domain.exception.ContratoInvalidoException;

import java.math.BigDecimal;

public record PoliticaJulgamento(
        BigDecimal pesoEscopo,
        BigDecimal pesoRisco,
        BigDecimal pesoCusto,
        BigDecimal pesoMaturidade,
        BigDecimal corteAprovado,
        BigDecimal corteCondicoes
) {
    private static void validarNaoNulo(String nome, BigDecimal valor) {
        if (valor == null) {
            throw new ContratoInvalidoException(nome + " não pode ser nulo");
        }
    }

    private static void validarPeso(String nome, BigDecimal peso) {
        validarNaoNulo(nome, peso);
        if (peso.compareTo(BigDecimal.ZERO) <= 0 || peso.compareTo(BigDecimal.ONE) >= 0) {
            throw new ContratoInvalidoException(nome + " deve estar entre 0 e 1");
        }
    }

    public PoliticaJulgamento {
        validarPeso("Peso Escopo", pesoEscopo);
        validarPeso("Peso Risco", pesoRisco);
        validarPeso("Peso Custo", pesoCusto);
        validarPeso("Peso Maturidade", pesoMaturidade);

        BigDecimal somaPesos = pesoEscopo.add(pesoRisco).add(pesoCusto).add(pesoMaturidade);
        if (somaPesos.compareTo(BigDecimal.ONE) != 0) {
            throw new ContratoInvalidoException("A soma dos pesos deve ser exatamente 1.00, mas foi " + somaPesos);
        }

        validarNaoNulo("Corte Aprovado", corteAprovado);
        validarNaoNulo("Corte Condições", corteCondicoes);
        if (corteCondicoes.compareTo(BigDecimal.ZERO) < 0
                || corteAprovado.compareTo(BigDecimal.TEN) > 0
                || corteAprovado.compareTo(corteCondicoes) <= 0) {
            throw new ContratoInvalidoException("Limiares de corte inválidos: deve satisfazer 0 <= corteCondicoes < corteAprovado <= 10");
        }
    }
}
