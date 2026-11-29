package br.edu.ifsp.labreserva.service;

/** Base das falhas da aplicação (a feature/service-layer mapeia cada subtipo para um status HTTP). */
public class AplicacaoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public AplicacaoException(String mensagem) { super(mensagem); }
    public AplicacaoException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
