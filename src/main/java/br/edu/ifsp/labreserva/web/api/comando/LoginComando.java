package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.web.api.ErroApiException;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.service.AuthServiceImpl;
import br.edu.ifsp.labreserva.model.Usuario;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.util.Optional;

/** S01 - Realiza a autenticação pela API. */
public class LoginComando implements Comando {

    private final AuthService authService = new AuthServiceImpl();
    private final Gson gson = new Gson();

    private static class DadosLogin {
        String email;
        String senha;
    }

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        DadosLogin dados;

        try {
            dados = gson.fromJson(ctx.lerCorpo(), DadosLogin.class);
        } catch (JsonSyntaxException e) {
            throw new ErroApiException(400, "JSON inválido.");
        }

        if (dados == null || dados.email == null ||
                dados.senha == null || dados.email.isBlank() ||
                dados.senha.isBlank()) {

            throw new ErroApiException(400,
                    "E-mail e senha são obrigatórios.");
        }

        try {
          
            Optional<Usuario> resultado =
                    authService.autenticar(dados.email.trim(), dados.senha);

            if (resultado.isEmpty()) {
                throw new ErroApiException(401,
                        "E-mail ou senha inválidos.");
            }

            Usuario usuario = resultado.get();

            UsuarioSessao sessao = new UsuarioSessao(
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getPerfil()
            );

            ctx.iniciarSessao(sessao);

            ctx.responder(200, gson.toJson(sessao));

        } catch (AplicacaoException e) {
            throw new ErroApiException(500,
                    "Erro ao realizar autenticação.");
        }
    }
}