package br.tribunal.domain.dtos;

import br.tribunal.domain.AcaoMemoria;

public record PropostaMemoria(AcaoMemoria acaoMemoria, String referencia, boolean statusVivenciados, String categoria,
                              String titulo,String conteudo) {
    private static void validarCampos(String nome, Object campo) {
        if (campo == null || (campo instanceof String && ((String) campo).isBlank())) {
            throw new IllegalArgumentException(nome + " não pode ser nulo ou vazio");
        }
    }
    // construtor compacto
    public PropostaMemoria {
        validarCampos("Ação Memória", acaoMemoria);
        if(acaoMemoria != null) {
            validarCampos("Referência", referencia);
            validarCampos("Categoria", categoria);
            validarCampos("Título", titulo);
            validarCampos("Conteúdo", conteudo);
        }
    }
}
