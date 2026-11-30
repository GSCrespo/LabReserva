package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.web.UsuarioSessao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@WebServlet("/login")
public class LoginPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        encaminhar(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        List<String> erros = new ArrayList<>();

        String email = req.getParameter("email");
        String senha = req.getParameter("senha");

        if (email == null || email.isBlank()) {
            erros.add("Informe o e-mail.");
        }

        if (senha == null || senha.isEmpty()) {
            erros.add("Informe a senha.");
        }

        if (erros.isEmpty()) {

            try {
                Optional<Usuario> resultado =
                        authService.autenticar(email.trim(), senha);

                if (resultado.isPresent()) {

                    Usuario usuario = resultado.get();

                    HttpSession sessao = req.getSession();

                    req.changeSessionId();

                    UsuarioSessao usuarioLogado = new UsuarioSessao(
                            usuario.getId(),
                            usuario.getNome(),
                            usuario.getPerfil()
                    );

                    sessao.setAttribute(
                            UsuarioSessao.ATRIBUTO,
                            usuarioLogado
                    );

                    resp.sendRedirect(req.getContextPath() + "/agenda");

                    return;
                }

                erros.add("E-mail ou senha inválidos.");

            } catch (SQLException e) {
                log("Erro ao autenticar usuário", e);
                erros.add("Não foi possível realizar o login.");
            }
        }

        encaminharComErros(req, resp, "login.jsp", erros);
    }
}