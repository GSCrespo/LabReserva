package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

/** PATCH /api/reservas/{id}/aprovar -> 204. Só traduz entrada e saída; a regra está no ReservaService. */
public class AprovarReservaComando implements Comando {

    private final ReservaService reservaService;

    public AprovarReservaComando(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @Override
    public void executar(ContextoApi ctx) {
        UsuarioSessao usuario = ctx.exigirUsuario();
        long id = ctx.idCaminho("id");
        reservaService.aprovar(usuario.paraUsuario(), id);   // 403, 404, 409 e 422 saem como exceção
        ctx.semConteudo();
    }
}
