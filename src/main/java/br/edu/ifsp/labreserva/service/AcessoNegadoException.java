package br.edu.ifsp.labreserva.service;

/** Perfil sem permissão para a operação. Futuro HTTP 403. */
public class AcessoNegadoException extends ErroNegocioException {
    private static final long serialVersionUID = 1L;

    public AcessoNegadoException(String mensagem) { super(mensagem); }
}
