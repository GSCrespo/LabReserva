package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.dto.UsuarioSessaoDTO;
import br.edu.ifsp.labreserva.mapper.UsuarioMapper;

import com.google.gson.Gson;
import java.io.IOException;

public class MeComando implements Comando {

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        UsuarioSessao usuario = ctx.exigirUsuario();

        UsuarioSessaoDTO dto = UsuarioMapper.paraDTO(usuario);

        Gson gson = new Gson();

        ctx.responder(200, gson.toJson(dto));
    }
}