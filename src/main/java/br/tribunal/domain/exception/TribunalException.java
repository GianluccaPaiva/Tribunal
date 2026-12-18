package br.tribunal.domain.exception;

public abstract class TribunalException extends RuntimeException {
    protected TribunalException(String mensagem) {
        super(mensagem);
    }

    protected TribunalException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
