package br.edu.ifsp.labreserva.service;

/** Regra de negócio violada (antecedência, duração, limite de reservas...). Futuro HTTP 422. */
public class RegraNegocioException extends ErroNegocioException {
    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) { super(mensagem); }
}
