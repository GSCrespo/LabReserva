package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.web.api.comando.AprovarReservaComando;
import br.edu.ifsp.labreserva.web.api.comando.LogoutComando;
import br.edu.ifsp.labreserva.web.api.comando.MeComando;

/**
 * Registro de todos os endpoints da API (tabela 5.2). Para criar um endpoint novo, basta
 * trocar o ComandoPendente por um Comando real (ou acrescentar uma linha): o FrontControllerApi não muda.
 */
public final class RotasApi {

    private RotasApi() { }

    public static void registrar(Roteador r) {
        ReservaService reservaService = new ReservaService();

        r.registrar("POST",   "/auth/login",               new ComandoPendente("S01, A01"));
        r.registrar("POST", "/auth/logout", 			   new LogoutComando());
	     // S03 - Retorna os dados do usuário autenticado.
	    r.registrar("GET", "/auth/me", 					   new MeComando());
	    
        r.registrar("GET",    "/laboratorios",             new ComandoPendente("L01, A01"));
        r.registrar("POST",   "/laboratorios",             new ComandoPendente("L01, A01"));
        r.registrar("PUT",    "/laboratorios/{id}",        new ComandoPendente("L01, A01"));

        r.registrar("GET",    "/reservas",                 new ComandoPendente("L01, A01"));
        r.registrar("POST",   "/reservas",                 new ComandoPendente("D01, A01"));
        r.registrar("POST",   "/reservas/recorrentes",     new ComandoPendente("D01, A01"));
        r.registrar("DELETE", "/reservas/{id}",            new ComandoPendente("L01, A01"));
        r.registrar("PATCH",  "/reservas/{id}/aprovar",    new AprovarReservaComando(reservaService));
        r.registrar("PATCH",  "/reservas/{id}/recusar",    new ComandoPendente("L01, A01"));

        r.registrar("GET",    "/dashboard",                new ComandoPendente("D02, A01"));
        r.registrar("GET",    "/publico/agenda",           new ComandoPendente("D03, A01"));
    }
}
