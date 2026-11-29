package br.edu.ifsp.labreserva.service;

/** Registro inexistente. Futuro HTTP 404. */
public class NaoEncontradoException extends AplicacaoException {
    private static final long serialVersionUID = 1L;

    public NaoEncontradoException(String mensagem) { super(mensagem); }
}
