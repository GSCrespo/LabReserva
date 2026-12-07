package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.listener.SessaoListener;
import br.edu.ifsp.labreserva.service.DashboardService;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

import com.google.gson.Gson;

import java.io.IOException;
import java.sql.SQLException;

public class DashboardComando implements Comando {

    private final DashboardService dashboardService =
            new DashboardService();

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        UsuarioSessao usuario = ctx.exigirUsuario();

        if (!usuario.isAdmin()) {
            ctx.responder(403,
                    "{\"erro\":\"Acesso negado\"}");
            return;
        }

        try {

            DashboardDTO dto = dashboardService.gerarDashboard(
                    SessaoListener.getUsuariosOnline());

            Gson gson = new Gson();

            ctx.responder(200, gson.toJson(dto));

        } catch (SQLException e) {

            ctx.responder(500,
                    "{\"erro\":\"Erro ao carregar dashboard\"}");
        }
    }
}