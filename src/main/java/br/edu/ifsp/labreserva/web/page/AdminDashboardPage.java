package br.edu.ifsp.labreserva.web.page;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

import br.edu.ifsp.labreserva.listener.SessaoListener;
import br.edu.ifsp.labreserva.service.DashboardService;
import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.web.UsuarioSessao;

@WebServlet("/admin/dashboard")
public class AdminDashboardPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    private final DashboardService dashboardService =
            new DashboardService();

    @Override
    protected void doGet(HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

        UsuarioSessao usuario = usuarioOuLogin(req, resp);

        if (usuario == null) {
            return;
        }

        if (!usuario.isAdmin()) {
            resp.sendError(403);
            return;
        }

        try {

            DashboardDTO dashboard = dashboardService.gerarDashboard(
                    SessaoListener.getUsuariosOnline());

            req.setAttribute("dashboard", dashboard);

            encaminhar(req, resp, "admin/dashboard.jsp");

        } catch (SQLException e) {
            throw new ServletException(
                    "Erro ao carregar dashboard", e);
        }
    }
}