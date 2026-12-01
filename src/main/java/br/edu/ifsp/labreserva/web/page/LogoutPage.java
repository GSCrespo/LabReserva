package br.edu.ifsp.labreserva.web.page;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** S02 - Encerra a sessão e redireciona para o login. */
@WebServlet("/logout")
public class LogoutPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

    	/** Busca a sessão existente. */
        HttpSession sessao = req.getSession(false);

        /** Encerra a sessão do usuário.*/
        if (sessao != null) {
            sessao.invalidate();
        }

        /** Redireciona para a página de login. */
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}