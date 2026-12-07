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

/**
 * Registro de todos os endpoints da API (tabela 5.2). Para criar um endpoint novo, basta
 * trocar o ComandoPendente por um Comando real (ou acrescentar uma linha): o FrontControllerApi não muda.
 */
public final class RotasApi {

    private RotasApi() { }

    public static void registrar(Roteador r) {
        ReservaService reservaService = new ReservaService();
        LaboratorioService laboratorioService = new LaboratorioService();
        
        r.registrar("POST", "/auth/login",   			   new LoginComando());
        r.registrar("POST", "/auth/logout", 			   new LogoutComando());
	    r.registrar("GET", "/auth/me", 					   new MeComando());
	    
	    r.registrar("GET", "/laboratorios",  	 		   new ListarLaboratoriosComando(laboratorioService));
	    r.registrar("POST", "/laboratorios", 	 	 	   new CadastrarLaboratorioComando(laboratorioService));
	    r.registrar("PUT", "/laboratorios/{id}", 	 	   new AtualizarLaboratorioComando(laboratorioService));
        r.registrar("GET",    "/reservas",                 new ComandoPendente("L01, A01"));
        r.registrar("POST", "/reservas", 				   new CriarReservaComando(reservaService));
        r.registrar("POST", "/reservas/recorrentes", 	   new ReservaRecorrenteComando(reservaService));
        r.registrar("DELETE", "/reservas/{id}",            new ComandoPendente("L01, A01"));
        r.registrar("PATCH",  "/reservas/{id}/aprovar",    new AprovarReservaComando(reservaService));
        r.registrar("PATCH",  "/reservas/{id}/recusar",    new ComandoPendente("L01, A01"));

        r.registrar("GET", "/dashboard",  	 	 	 	   new DashboardComando());
        r.registrar("GET", "/publico/agenda", 	  	 	   new AgendaPublicaComando());
    }
}
