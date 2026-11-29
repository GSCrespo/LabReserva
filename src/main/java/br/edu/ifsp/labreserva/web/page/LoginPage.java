package br.edu.ifsp.labreserva.web.page;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Page Controller de /login. A autenticação em si (S01/S02) entra na feature/sessao. */
@WebServlet("/login")
public class LoginPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        encaminhar(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<String> erros = new ArrayList<>();
        String email = req.getParameter("email");
        String senha = req.getParameter("senha");
        if (email == null || email.isBlank()) erros.add("Informe o e-mail.");
        if (senha == null || senha.isEmpty()) erros.add("Informe a senha.");

        if (erros.isEmpty()) {
            // TODO (S01/S02, feature/sessao): AuthService.autenticar(email, senha), trocar o id da sessão,
            // guardar UsuarioSessao e responder com redirect para /agenda.
            erros.add("A autenticação será implementada na feature/sessao (S01).");
        }
        encaminharComErros(req, resp, "login.jsp", erros);
    }
}
