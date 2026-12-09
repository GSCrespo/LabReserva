package br.edu.ifsp.labreserva.service;

import java.util.List;

/**
 * Falha "esperada" de uso (dados inválidos, regra violada, conflito, não encontrado, acesso negado):
 * a mensagem pode ser mostrada ao usuário. Falhas de infraestrutura (banco) são AplicacaoException comuns.
 */
public abstract class ErroNegocioException extends AplicacaoException {
    private static final long serialVersionUID = 1L;

    protected ErroNegocioException(String mensagem) { super(mensagem); }

    /** Mensagens para exibir ao usuário (uma só, exceto em DadosInvalidosException). */
    public List<String> getMensagens() { return List.of(getMessage()); }
}
