package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

import java.io.IOException;

public class RecusarReservaComando implements Comando {

    private final ReservaService reservaService;

    public RecusarReservaComando(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        UsuarioSessao usuario = ctx.exigirUsuario();

        long id = ctx.idCaminho("id");

        reservaService.recusar(usuario.paraUsuario(), id);

        ctx.semConteudo();
    }
}