package br.edu.ifsp.labreserva.service;

import java.util.List;

/** Dados de entrada inválidos (formato). Futuro HTTP 400. Traz todas as mensagens de uma vez. */
public class DadosInvalidosException extends ErroNegocioException {
    private static final long serialVersionUID = 1L;

    private final List<String> mensagens;

    public DadosInvalidosException(List<String> mensagens) {
        super(String.join(" ", mensagens));
        this.mensagens = List.copyOf(mensagens);
    }

    public DadosInvalidosException(String mensagem) {
        this(List.of(mensagem));
    }

    @Override
    public List<String> getMensagens() { return mensagens; }
}
