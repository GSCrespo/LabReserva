package br.edu.ifsp.labreserva.web.page;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import br.edu.ifsp.labreserva.listener.SessaoListener;

/**
 * Page Controller de /admin/dashboard. O conteúdo (DashboardService e DTO agregado)
 * entra na feature/dto (D02); por ora a página só existe e informa isso.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (usuarioOuLogin(req, resp) == null) return;
        req.setAttribute("usuariosOnline", SessaoListener.getUsuariosOnline());
        encaminhar(req, resp, "admin/dashboard.jsp");
    }
}
