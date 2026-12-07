package br.edu.ifsp.labreserva.web.api.comando;

import br.edu.ifsp.labreserva.web.api.Comando;
import br.edu.ifsp.labreserva.web.api.ContextoApi;
import br.edu.ifsp.labreserva.web.api.ErroApiException;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.model.Usuario;

import br.edu.ifsp.labreserva.dto.LoginDTO;
import br.edu.ifsp.labreserva.dto.UsuarioDTO;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/** S01 - Realiza a autenticação pela API. */
public class LoginComando implements Comando {

    private final AuthService authService = new AuthService();
    private final Gson gson = new Gson();

    @Override
    public void executar(ContextoApi ctx) throws IOException {

        LoginDTO dados;

        try {
            dados = gson.fromJson(ctx.lerCorpo(), LoginDTO.class);
        } catch (JsonSyntaxException e) {
            throw new ErroApiException(400, "JSON inválido.");
        }

        if (dados == null || dados.getEmail() == null ||
                dados.getSenha() == null ||
                dados.getEmail().isBlank() ||
                dados.getSenha().isBlank()) {

            throw new ErroApiException(400,
                    "E-mail e senha são obrigatórios.");
        }

        try {

            Optional<Usuario> resultado =
                    authService.autenticar(
                            dados.getEmail().trim(),
                            dados.getSenha()
                    );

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

            UsuarioDTO dto = new UsuarioDTO(
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getEmail(),
                    usuario.getPerfil()
            );

            ctx.responder(200, gson.toJson(dto));

        } catch (SQLException e) {
            throw new ErroApiException(500,
                    "Erro ao realizar autenticação.");
        }
    }
}