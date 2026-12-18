package br.tribunal.domain.exception;

public class PayloadInvalidoException extends TribunalException {
    public PayloadInvalidoException(String mensagem) {
        super(mensagem);
    }

    public PayloadInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
