package br.edu.ifsp.labreserva.web.api;

import java.io.IOException;

/** Padrão Command: cada endpoint da API é um Comando registrado em RotasApi. */
public interface Comando {
    void executar(ContextoApi ctx) throws IOException;
}
