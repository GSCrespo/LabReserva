package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.web.UsuarioSessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

/** Page Controller de /minhas-reservas. O botão de cancelar entra com o serviço de cancelamento (L01). */
@WebServlet("/minhas-reservas")
public class MinhasReservasPage extends PaginaServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioSessao usuario = usuarioOuLogin(req, resp);
        if (usuario == null) return;

        // TODO (L01, feature/service-layer): trocar o acesso direto aos DAOs pelo serviço "minhas reservas".
        try (Connection conn = ConnectionFactory.getConnection()) {
            req.setAttribute("reservas", new ReservaDAO(conn).listarPorUsuario(usuario.getId()));
            req.setAttribute("labs", laboratoriosPorId(conn));
        } catch (SQLException e) {
            throw new ServletException("Erro ao consultar as reservas.", e);
        }
        encaminhar(req, resp, "minhas-reservas.jsp");
    }
}
