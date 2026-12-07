package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.dto.UsuarioSessaoDTO;

import com.google.gson.Gson;
import java.io.IOException;

/** S03 - Retorna os dados do usuário autenticado. */
public class MeComando implements Comando {

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        UsuarioSessao usuario = ctx.exigirUsuario();

        UsuarioSessaoDTO dto = new UsuarioSessaoDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getPerfil()
        );

        Gson gson = new Gson();
        String json = gson.toJson(dto);

        ctx.responder(200, json);
    }
}