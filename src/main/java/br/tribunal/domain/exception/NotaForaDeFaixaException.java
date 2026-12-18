package br.tribunal.domain.exception;

public class NotaForaDeFaixaException extends TribunalException {
    public NotaForaDeFaixaException(String nomeCampo) {
        super(nomeCampo + " deve estar entre 0 e 10");
    }
}
