package br.edu.ifsp.labreserva.web.api;

/** Endpoint já registrado, mas cujo serviço de apoio ainda não existe: responde 501 em JSON. */
public class ComandoPendente implements Comando {

    private final String etapa;

    public ComandoPendente(String etapa) {
        this.etapa = etapa;
    }

    @Override
    public void executar(ContextoApi ctx) {
        throw new ErroApiException(501, "Endpoint ainda não implementado (" + etapa + ").");
    }
}
