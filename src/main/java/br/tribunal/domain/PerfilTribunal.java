package br.tribunal.domain;

import br.tribunal.domain.dtos.PoliticaJulgamento;

import java.math.BigDecimal;

public enum PerfilTribunal {
    PADRAO(new PoliticaJulgamento(
            new BigDecimal("0.30"),
            new BigDecimal("0.30"),
            new BigDecimal("0.20"),
            new BigDecimal("0.20"),
            new BigDecimal("7.50"),
            new BigDecimal("5.00")
    )),
    RIGOROSO(new PoliticaJulgamento(
            new BigDecimal("0.25"),
            new BigDecimal("0.40"),
            new BigDecimal("0.15"),
            new BigDecimal("0.20"),
            new BigDecimal("8.00"),
            new BigDecimal("6.00")
    )),
    MVP(new PoliticaJulgamento(
            new BigDecimal("0.35"),
            new BigDecimal("0.20"),
            new BigDecimal("0.30"),
            new BigDecimal("0.15"),
            new BigDecimal("7.00"),
            new BigDecimal("4.50")
    ));

    private final PoliticaJulgamento politica;

    PerfilTribunal(PoliticaJulgamento politica) {
        this.politica = politica;
    }

    public PoliticaJulgamento politica() {
        return politica;
    }
}
