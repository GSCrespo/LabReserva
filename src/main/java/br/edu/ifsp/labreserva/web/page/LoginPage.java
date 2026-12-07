package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.service.AuthServiceImpl;
import br.edu.ifsp.labreserva.web.UsuarioSessao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@WebServlet("/login")
public class LoginPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final AuthService authService = new AuthServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Recupera os cookies do navegador.
        Cookie[] cookies = req.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("lembrarEmail".equals(cookie.getName())) {
                    req.setAttribute("emailLembrado", cookie.getValue());
                    break;
                }
            }
        }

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
                    
                 // S04: verifica se o usuário deseja lembrar o e-mail.
                    String lembrarEmail = req.getParameter("lembrarEmail");

                    Cookie cookie = new Cookie("lembrarEmail", email.trim());

                    cookie.setHttpOnly(true);
                    cookie.setPath(req.getContextPath());
                    cookie.setSecure(req.isSecure());

                    if ("true".equals(lembrarEmail)) {
                        // Mantém o cookie por 30 dias.
                        cookie.setMaxAge(30 * 24 * 60 * 60);
                    } else {
                        // Remove o cookie caso a opção não esteja marcada.
                        cookie.setMaxAge(0);
                    }

                    resp.addCookie(cookie);

                    resp.sendRedirect(req.getContextPath() + "/agenda");

                    return;
                }

                erros.add("E-mail ou senha inválidos.");

            } catch (AplicacaoException e) {
                throw new ServletException(e);
            }
        }

        encaminharComErros(req, resp, "login.jsp", erros);
    }
}