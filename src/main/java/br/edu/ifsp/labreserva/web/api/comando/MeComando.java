package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import com.google.gson.Gson;
import java.io.IOException;

/** S03 - Retorna os dados do usuário autenticado. */
public class MeComando implements Comando {

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        /** Verifica se existe um usuário autenticado. */
        UsuarioSessao usuario = ctx.exigirUsuario();

        /** Converte os dados da sessão para JSON.*/
        Gson gson = new Gson();
        String json = gson.toJson(usuario);

        /** Retorna os dados do usuário com status HTTP 200.*/
        ctx.responder(200, json);
    }
}