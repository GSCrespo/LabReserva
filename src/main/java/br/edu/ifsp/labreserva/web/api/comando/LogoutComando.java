package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;

/** POST /api/auth/logout -> 204. Encerra a sessão do usuário. */
public class LogoutComando implements Comando {

    @Override
    public void executar(ContextoApi ctx) {
        ctx.encerrarSessao();
        
        /** Retorna a resposta HTTP 204 (sem conteúdo). */
        ctx.semConteudo();
    }
}