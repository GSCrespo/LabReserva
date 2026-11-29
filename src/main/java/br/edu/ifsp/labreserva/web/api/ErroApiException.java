package br.edu.ifsp.labreserva.web.api;

/** Erro da API com status HTTP próprio (400, 401, 501...). O Front Controller o converte em {"erro": "..."}. */
public class ErroApiException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final int status;

    public ErroApiException(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public int getStatus() { return status; }
}
