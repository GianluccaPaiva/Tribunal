package br.tribunal.domain.dtos;

import java.math.BigDecimal;

public record NotasCriterios(BigDecimal escopo, BigDecimal risco, BigDecimal custo, BigDecimal maturidade) {
    private static void validarNotas(String nome, BigDecimal campo) {
        if (campo == null || campo.compareTo(BigDecimal.ZERO) < 0 || campo.compareTo(BigDecimal.TEN) > 0) {
            throw new IllegalArgumentException(nome + " deve estar entre 0 e 10");
        }
    }
    // construtor compacto
    public NotasCriterios {
        validarNotas("Escopo", escopo);
        validarNotas("Risco", risco);
        validarNotas("Custo", custo);
        validarNotas("Maturidade", maturidade);
    }
}
