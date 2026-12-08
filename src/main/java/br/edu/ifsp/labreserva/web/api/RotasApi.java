package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.web.api.comando.AprovarReservaComando;
import br.edu.ifsp.labreserva.web.api.comando.AtualizarLaboratorioComando;
import br.edu.ifsp.labreserva.web.api.comando.LogoutComando;
import br.edu.ifsp.labreserva.web.api.comando.MeComando;
import br.edu.ifsp.labreserva.web.api.comando.LoginComando;
import br.edu.ifsp.labreserva.web.api.comando.CriarReservaComando;
import br.edu.ifsp.labreserva.web.api.comando.ReservaRecorrenteComando;
import br.edu.ifsp.labreserva.web.api.comando.DashboardComando;
import br.edu.ifsp.labreserva.web.api.comando.AgendaPublicaComando;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.web.api.comando.ListarLaboratoriosComando;
import br.edu.ifsp.labreserva.web.api.comando.CadastrarLaboratorioComando;
import br.edu.ifsp.labreserva.web.api.comando.ListarReservasComando;
import br.edu.ifsp.labreserva.web.api.comando.CancelarReservaComando;
import br.edu.ifsp.labreserva.web.api.comando.RecusarReservaComando;

/**
 * Registro de todos os endpoints da API (tabela 5.2).
 */
public final class RotasApi {

    private RotasApi() { }

    public static void registrar(Roteador r) {

        ReservaService reservaService = new ReservaService();
        LaboratorioService laboratorioService = new LaboratorioService();

        r.registrar("POST",   "/auth/login",              new LoginComando());
        r.registrar("POST",   "/auth/logout",             new LogoutComando());
        r.registrar("GET",    "/auth/me",                 new MeComando());
        
        r.registrar("GET",    "/laboratorios",            new ListarLaboratoriosComando(laboratorioService));
        r.registrar("POST",   "/laboratorios",            new CadastrarLaboratorioComando(laboratorioService));
        r.registrar("PUT",    "/laboratorios/{id}",       new AtualizarLaboratorioComando(laboratorioService));
        
        r.registrar("GET",    "/reservas",                new ListarReservasComando(reservaService));
        r.registrar("POST",   "/reservas",                new CriarReservaComando(reservaService));
        r.registrar("POST",   "/reservas/recorrentes",    new ReservaRecorrenteComando(reservaService));
        r.registrar("DELETE", "/reservas/{id}",           new CancelarReservaComando(reservaService));
        r.registrar("PATCH",  "/reservas/{id}/aprovar",    new AprovarReservaComando(reservaService));
        r.registrar("PATCH",  "/reservas/{id}/recusar",    new RecusarReservaComando(reservaService));
        
        r.registrar("GET",    "/dashboard",               new DashboardComando());
        r.registrar("GET",    "/publico/agenda",           new AgendaPublicaComando());
        
    }
}